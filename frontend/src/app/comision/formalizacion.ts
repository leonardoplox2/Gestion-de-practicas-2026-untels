import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { NOMBRE_ESTADO, claseEstado, descargar } from '../practica';
import { VistaPlaza, pasoPendiente } from '../plaza';

interface Docente { usuario: string; nombre: string; }

/** CU-11, CU-12, CU-14 y CU-15: la Comisión verifica la entidad, formaliza, registra la ficha y asigna supervisor. */
@Component({
  selector: 'app-formalizacion',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Formalización de prácticas</h2>
    <p class="subtitulo-pagina">Verifica la entidad (Art. 20), registra el convenio o la carta de aceptación, la ficha F-04 y el docente supervisor.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (lista().length) {
      <div class="tarjeta">
        <app-buscador [tabla]="tabla" pista="Estudiante, código, entidad o RUC" />
        <table class="tabla">
          <thead><tr><th>Estudiante</th><th>Entidad</th><th>Periodo</th><th>Estado</th><th>Siguiente paso</th></tr></thead>
          <tbody>
            @for (v of tabla.visibles(); track v.practica.id) {
              @let p = v.plaza!;
              <tr>
                <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.codigoEstudiante }}</small></td>
                <td>{{ p.razonSocial }}<br /><small>RUC {{ p.ruc }} · {{ p.area }}@if (p.trabajoActual) { · Art. 28 }</small></td>
                <td>{{ p.fechaInicio | date: 'dd/MM/yy' }} – {{ p.fechaFin | date: 'dd/MM/yy' }}</td>
                <td><span [class]="'estado ' + clase(v.practica.estado)">{{ nombre[v.practica.estado] }}</span></td>
                <td>
                  <div class="acciones">
                    @switch (paso(v)) {
                      @case ('Verificar entidad (Art. 20)') {
                        <button class="boton boton-chico" type="button" (click)="verificar(v, true)">Entidad apta</button>
                        <input [(ngModel)]="motivo[v.practica.id]" placeholder="Motivo si no es apta" />
                        <button class="boton boton-chico boton-secundario" type="button" (click)="verificar(v, false)">No apta</button>
                      }
                      @case ('Registrar convenio o carta de aceptación') {
                        <select [(ngModel)]="doc[v.practica.id].tipo" aria-label="Tipo de documento">
                          <option value="CONVENIO">Convenio</option><option value="CARTA_ACEPTACION">Carta de aceptación</option>
                        </select>
                        <input [(ngModel)]="doc[v.practica.id].numero" placeholder="N.° de documento" />
                        <input type="date" [(ngModel)]="doc[v.practica.id].fecha" aria-label="Fecha del documento" />
                        <button class="boton boton-chico" type="button" (click)="formalizar(v)">Registrar</button>
                      }
                      @case ('Registrar ficha F-04') {
                        <button class="boton boton-chico" type="button" (click)="ficha(v)">Registrar ficha F-04</button>
                      }
                      @case ('Asignar docente supervisor') {
                        <button class="boton boton-chico boton-secundario" type="button" (click)="descargarFicha(v)">Ficha PDF</button>
                        <select [(ngModel)]="supervisor[v.practica.id]" aria-label="Docente supervisor">
                          <option value="">Elegir docente…</option>
                          @for (d of docentes(); track d.usuario) { <option [value]="d.usuario">{{ d.nombre }}</option> }
                        </select>
                        <button class="boton boton-chico" type="button" (click)="asignar(v)">Asignar</button>
                      }
                      @case ('Formalizada') {
                        <small>Supervisor: {{ v.supervisorNombre ?? '—' }}</small>
                        @if (p.fechaFicha) {
                          <button class="boton boton-chico boton-secundario" type="button" (click)="descargarFicha(v)">Ficha PDF</button>
                        }
                      }
                      @default { <small>{{ paso(v) }}</small> }
                    }
                  </div>
                </td>
              </tr>
            }
          </tbody>
        </table>
        <app-paginas [tabla]="tabla" />
      </div>
    } @else {
      <p class="aviso">No hay prácticas en formalización.</p>
    }
  `,
  styles: `.acciones input, .acciones select { max-width: 170px; }`,
})
export class Formalizacion {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly paso = pasoPendiente;
  protected readonly lista = signal<VistaPlaza[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly docentes = signal<Docente[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected motivo: Record<number, string> = {};
  protected supervisor: Record<number, string> = {};
  protected doc: Record<number, { tipo: string; numero: string; fecha: string }> = {};

  constructor() {
    this.cargar();
    this.http.get<Docente[]>(`${API_URL}/practicas/docentes`).subscribe((d) => this.docentes.set(d));
  }

  protected verificar(v: VistaPlaza, apta: boolean): void {
    this.accion(v, 'verificacion', { apta, motivo: this.motivo[v.practica.id] ?? '' }, apta ? 'Entidad verificada' : 'Entidad rechazada');
  }

  protected formalizar(v: VistaPlaza): void {
    this.accion(v, 'documento', this.doc[v.practica.id], 'Práctica formalizada');
  }

  protected ficha(v: VistaPlaza): void {
    this.accion(v, 'ficha', {}, 'Ficha F-04 registrada');
  }

  protected asignar(v: VistaPlaza): void {
    this.accion(v, 'supervisor', { docenteUsuario: this.supervisor[v.practica.id] ?? '' }, 'Supervisor asignado; la práctica está en curso');
  }

  protected descargarFicha(v: VistaPlaza): void {
    this.http.get(`${API_URL}/practicas/formalizacion/${v.practica.id}/ficha`, { responseType: 'blob' })
      .subscribe((pdf) => descargar(pdf, `ficha-${v.practica.codigoEstudiante}.pdf`));
  }

  private accion(v: VistaPlaza, ruta: string, cuerpo: object, ok: string): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/formalizacion/${v.practica.id}/${ruta}`, cuerpo).subscribe({
      next: () => { this.mensaje.set(`${ok}: ${v.practica.estudianteNombre}.`); this.cargar(); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo completar la acción.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaPlaza[]>(`${API_URL}/practicas/formalizacion`).subscribe({
      next: (l) => {
        for (const v of l) this.doc[v.practica.id] ??= { tipo: 'CONVENIO', numero: '', fecha: '' };
        this.lista.set(l);
      },
      error: () => this.error.set('No se pudo cargar la bandeja.'),
    });
  }
}
