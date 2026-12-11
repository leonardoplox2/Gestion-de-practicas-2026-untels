import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { nombresDeRoles } from '../menu';
import { Sesion } from '../sesion';

interface Usuario { id: string; usuario: string; nombre: string; apellido: string; correo: string; roles: string[]; habilitado: boolean; }

const POR_PAGINA = 30;

const ROLES = ['ESTUDIANTE', 'DIRECTOR', 'COMISION', 'PRESIDENTE_COMISION', 'DOCENTE', 'SECRETARIA', 'ENTIDAD', 'COORDINADOR', 'ADMIN'];

/** CU-36: el Administrador crea cuentas, cambia su rol, las habilita o deshabilita y restablece claves (Keycloak). */
@Component({
  selector: 'app-usuarios',
  imports: [FormsModule],
  template: `
    <h2 class="titulo-pagina">Usuarios y roles</h2>
    <p class="subtitulo-pagina">Las cuentas viven en Keycloak; al primer ingreso se pide cambiar la clave temporal.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <section class="tarjeta">
      <header class="tarjeta-cabecera"><h3>Nueva cuenta</h3></header>
      <form class="tarjeta-cuerpo formulario rejilla" (ngSubmit)="crear()">
        <label>Usuario<input name="usuario" [(ngModel)]="nuevo.usuario" required placeholder="nombre.apellido" /></label>
        <label>Nombre<input name="nombre" [(ngModel)]="nuevo.nombre" required /></label>
        <label>Apellido<input name="apellido" [(ngModel)]="nuevo.apellido" required /></label>
        <label>Correo institucional<input name="correo" type="email" [(ngModel)]="nuevo.correo" /></label>
        <label>Rol
          <select name="rol" [(ngModel)]="nuevo.rol">
            @for (r of roles; track r) { <option [value]="r">{{ nombre(r) }}</option> }
          </select>
        </label>
        @if (nuevo.rol === 'ENTIDAD') { <label>RUC de la entidad<input name="ruc" [(ngModel)]="nuevo.ruc" maxlength="11" /></label> }
        <div class="acciones"><button class="boton" type="submit">Crear cuenta</button></div>
      </form>
    </section>

    <div class="tarjeta seccion">
      <div class="tarjeta-cuerpo buscador">
        <label>Buscar
          <input type="search" [ngModel]="filtro()" (ngModelChange)="buscar($event)" placeholder="Usuario, nombre o correo" />
        </label>
        <small>{{ filtradas().length }} cuenta(s)</small>
      </div>
      <table class="tabla">
        <thead><tr><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Estado</th><th>Acciones</th></tr></thead>
        <tbody>
          @for (u of pagina(); track u.id) {
            <tr>
              <td>{{ u.usuario }}<br /><small>{{ u.correo }}</small></td>
              <td>{{ u.nombre }} {{ u.apellido }}</td>
              <td>
                @if (u.usuario === sesion.usuario) { {{ nombre(u.roles[0]) }} } @else {
                  <div class="acciones">
                    <select [(ngModel)]="rolNuevo[u.usuario]" [attr.aria-label]="'Rol de ' + u.usuario">
                      @for (r of roles; track r) { <option [value]="r">{{ nombre(r) }}</option> }
                    </select>
                    @if (rolNuevo[u.usuario] === 'ENTIDAD' && u.roles[0] !== 'ENTIDAD') {
                      <input [(ngModel)]="rucNuevo[u.usuario]" placeholder="RUC" maxlength="11" style="width: 8rem" />
                    }
                    @if (rolNuevo[u.usuario] !== u.roles[0]) {
                      <button class="boton boton-chico" type="button" (click)="cambiarRol(u)">Cambiar</button>
                    }
                  </div>
                }
              </td>
              <td><span class="estado" [class.estado-exito]="u.habilitado" [class.estado-error]="!u.habilitado">{{ u.habilitado ? 'Habilitada' : 'Deshabilitada' }}</span></td>
              <td>
                @if (u.usuario !== sesion.usuario) {
                  <div class="acciones">
                    <button class="boton boton-chico boton-secundario" type="button" (click)="restablecerClave(u)">Restablecer clave</button>
                    <button class="boton boton-chico" [class.boton-peligro]="u.habilitado" type="button" (click)="habilitar(u, !u.habilitado)">
                      {{ u.habilitado ? 'Deshabilitar' : 'Habilitar' }}</button>
                  </div>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5"><small>{{ cargando() ? 'Cargando…' : 'No hay cuentas.' }}</small></td></tr>
          }
        </tbody>
      </table>
      @if (paginas() > 1) {
        <nav class="tarjeta-cuerpo paginacion" aria-label="Páginas de cuentas">
          <button class="boton boton-chico" type="button" [disabled]="paginaActual() === 1" (click)="irA(paginaActual() - 1)">Anterior</button>
          <span>Página {{ paginaActual() }} de {{ paginas() }}</span>
          <button class="boton boton-chico" type="button" [disabled]="paginaActual() === paginas()" (click)="irA(paginaActual() + 1)">Siguiente</button>
        </nav>
      }
    </div>
  `,
  styles: `
    .rejilla { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 0.75rem; align-items: end; }
    .buscador { display: flex; gap: 1rem; align-items: end; justify-content: space-between; }
    .buscador label { flex: 1; max-width: 420px; }
    .paginacion { display: flex; gap: 1rem; align-items: center; justify-content: center; }
  `,
})
export class Usuarios {
  private readonly http = inject(HttpClient);
  protected readonly sesion = inject(Sesion);
  protected readonly roles = ROLES;
  protected readonly lista = signal<Usuario[]>([]);
  protected readonly cargando = signal(true);
  protected readonly filtro = signal('');
  protected readonly paginaActual = signal(1);
  protected readonly filtradas = computed(() => {
    const f = this.filtro().trim().toLowerCase();
    return f ? this.lista().filter((u) => `${u.usuario} ${u.nombre} ${u.apellido} ${u.correo ?? ''}`.toLowerCase().includes(f)) : this.lista();
  });
  protected readonly paginas = computed(() => Math.max(1, Math.ceil(this.filtradas().length / POR_PAGINA)));
  protected readonly pagina = computed(() => {
    const desde = (Math.min(this.paginaActual(), this.paginas()) - 1) * POR_PAGINA;
    return this.filtradas().slice(desde, desde + POR_PAGINA);
  });
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected rolNuevo: Record<string, string> = {};
  protected rucNuevo: Record<string, string> = {};
  protected nuevo = { usuario: '', nombre: '', apellido: '', correo: '', rol: 'ESTUDIANTE', ruc: '' };

  constructor() {
    this.cargar();
  }

  protected nombre(rol: string): string {
    return nombresDeRoles([rol]) || rol;
  }

  protected crear(): void {
    this.limpiar();
    this.http.post<{ usuario: string; claveTemporal: string }>(`${API_URL}/practicas/admin/usuarios`, this.nuevo).subscribe({
      next: (c) => {
        this.mensaje.set(`Cuenta ${c.usuario} creada. Clave temporal: ${c.claveTemporal} (entrégala por un medio seguro; se muestra una sola vez).`);
        this.nuevo = { usuario: '', nombre: '', apellido: '', correo: '', rol: 'ESTUDIANTE', ruc: '' };
        this.cargar();
      },
      error: (e) => this.fallo(e),
    });
  }

  protected cambiarRol(u: Usuario): void {
    this.limpiar();
    const rol = this.rolNuevo[u.usuario], ruc = this.rucNuevo[u.usuario] ?? null;
    this.http.put(`${API_URL}/practicas/admin/usuarios/${u.usuario}/rol`, { rol, ruc }).subscribe({
      next: () => { this.mensaje.set(`${u.usuario} ahora es ${this.nombre(rol)}.`); this.cargar(); },
      error: (e) => { this.fallo(e); this.cargar(); },
    });
  }

  protected buscar(texto: string): void {
    this.filtro.set(texto);
    this.paginaActual.set(1);
  }

  protected irA(n: number): void {
    this.paginaActual.set(Math.min(Math.max(1, n), this.paginas()));
  }

  protected restablecerClave(u: Usuario): void {
    this.limpiar();
    this.http.post<{ usuario: string; claveTemporal: string }>(`${API_URL}/practicas/admin/usuarios/${u.usuario}/clave`, {}).subscribe({
      next: (c) => {
        this.mensaje.set(`Nueva clave temporal de ${c.usuario}: ${c.claveTemporal} (entrégala por un medio seguro; al ingresar deberá cambiarla).`);
        window.scrollTo({ top: 0, behavior: 'smooth' }); // el aviso con la clave está arriba de la lista
      },
      error: (e) => this.fallo(e),
    });
  }

  protected habilitar(u: Usuario, habilitado: boolean): void {
    this.limpiar();
    this.http.put(`${API_URL}/practicas/admin/usuarios/${u.usuario}/habilitado`, { habilitado }).subscribe({
      next: () => { this.mensaje.set(`Cuenta ${u.usuario} ${habilitado ? 'habilitada' : 'deshabilitada'}.`); this.cargar(); },
      error: (e) => this.fallo(e),
    });
  }

  private cargar(): void {
    this.http.get<Usuario[]>(`${API_URL}/practicas/admin/usuarios`).subscribe({
      next: (l) => {
        this.lista.set(l);
        this.rolNuevo = Object.fromEntries(l.map((u) => [u.usuario, u.roles[0]]));
        this.cargando.set(false);
      },
      error: (e) => { this.fallo(e); this.cargando.set(false); },
    });
  }

  private limpiar(): void { this.mensaje.set(''); this.error.set(''); }

  private fallo(e: HttpErrorResponse): void { this.error.set(e.error?.detail ?? 'No se pudo completar la operación.'); }
}
