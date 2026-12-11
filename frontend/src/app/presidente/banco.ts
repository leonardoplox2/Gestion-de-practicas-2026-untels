import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';

interface Criterio { codigo: string; seccion: string; criterio: string; observacionTipo: string; orden: number; vigente: boolean; }

/** CU-44: banco de observaciones y plantilla F-06 que usa la IA en la preevaluación (CU-40). */
@Component({
  selector: 'app-banco',
  imports: [Buscador, Paginas, FormsModule],
  template: `
    <h2 class="titulo-pagina">Banco de observaciones</h2>
    <p class="subtitulo-pagina">La IA revisa cada informe contra los criterios vigentes. Un criterio no se borra: se retira.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <section class="tarjeta">
      <header class="tarjeta-cabecera"><h3>{{ editando() ? 'Editar ' + form.codigo : 'Nuevo criterio' }}</h3></header>
      <form class="tarjeta-cuerpo formulario rejilla" (ngSubmit)="guardar()">
        <label>Código<input name="codigo" [(ngModel)]="form.codigo" [readonly]="editando()" placeholder="OBS-31" /></label>
        <label>Sección del F-06<input name="seccion" [(ngModel)]="form.seccion" /></label>
        <label>Orden<input name="orden" type="number" min="1" [(ngModel)]="form.orden" /></label>
        <label class="ancho">Criterio (qué debe cumplir)<input name="criterio" [(ngModel)]="form.criterio" maxlength="300" /></label>
        <label class="ancho">Observación tipo (si no cumple)<input name="obs" [(ngModel)]="form.observacionTipo" maxlength="300" /></label>
        <div class="acciones">
          <button class="boton" type="submit">{{ editando() ? 'Guardar cambios' : 'Agregar al banco' }}</button>
          @if (editando()) { <button class="boton boton-secundario" type="button" (click)="nuevo()">Cancelar</button> }
        </div>
      </form>
    </section>

    <div class="tarjeta seccion">
      <app-buscador [tabla]="tabla" pista="Código, criterio o texto" />
      <table class="tabla">
        <thead><tr><th>Código</th><th>Sección</th><th>Criterio</th><th>Observación tipo</th><th>Estado</th><th></th></tr></thead>
        <tbody>
          @for (c of tabla.visibles(); track c.codigo) {
            <tr [class.retirado]="!c.vigente">
              <td class="codigo">{{ c.codigo }}</td><td>{{ c.seccion }}</td><td>{{ c.criterio }}</td><td>{{ c.observacionTipo }}</td>
              <td><span class="estado" [class.estado-exito]="c.vigente">{{ c.vigente ? 'Vigente' : 'Retirado' }}</span></td>
              <td>
                <div class="acciones">
                  <button class="boton boton-chico boton-secundario" type="button" (click)="editar(c)">Editar</button>
                  <button class="boton boton-chico" [class.boton-peligro]="c.vigente" type="button" (click)="alternar(c)">{{ c.vigente ? 'Retirar' : 'Reactivar' }}</button>
                </div>
              </td>
            </tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
  styles: `
    .rejilla { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 0.75rem; align-items: end; }
    .ancho { grid-column: 1 / -1; }
    .codigo { white-space: nowrap; }
    tr.retirado td { color: var(--texto-suave); }
  `,
})
export class Banco {
  private readonly http = inject(HttpClient);
  protected readonly lista = signal<Criterio[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly editando = signal(false);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected form: Criterio = this.vacio();

  constructor() {
    this.cargar();
  }

  protected nuevo(): void { this.form = this.vacio(); this.editando.set(false); }

  protected editar(c: Criterio): void { this.form = { ...c }; this.editando.set(true); }

  protected guardar(): void {
    const peticion = this.editando()
      ? this.http.put<Criterio>(`${API_URL}/practicas/banco/${this.form.codigo}`, this.form)
      : this.http.post<Criterio>(`${API_URL}/practicas/banco`, this.form);
    this.enviar(peticion, `Criterio ${this.form.codigo} guardado.`);
  }

  protected alternar(c: Criterio): void {
    this.enviar(this.http.put<Criterio>(`${API_URL}/practicas/banco/${c.codigo}`, { ...c, vigente: !c.vigente }),
      `Criterio ${c.codigo} ${c.vigente ? 'retirado' : 'reactivado'}.`);
  }

  private enviar(peticion: Observable<Criterio>, texto: string): void {
    this.mensaje.set(''); this.error.set('');
    peticion.subscribe({
      next: () => { this.mensaje.set(texto); this.nuevo(); this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo guardar.'),
    });
  }

  private cargar(): void {
    this.http.get<Criterio[]>(`${API_URL}/practicas/banco`).subscribe((l) => {
      this.lista.set(l);
      if (!this.editando()) this.form.orden = Math.max(0, ...l.map((c) => c.orden)) + 1;
    });
  }

  private vacio(): Criterio { return { codigo: '', seccion: '', criterio: '', observacionTipo: '', orden: 1, vigente: true }; }
}
