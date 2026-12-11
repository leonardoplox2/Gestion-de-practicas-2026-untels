import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { Practica } from '../practica';
import { Sesion } from '../sesion';
import { Incidencia } from '../seguimiento';

interface IncidenciaVista { incidencia: Incidencia; practica: Practica; }

/** CU-20 y CU-21: incidencias reportadas; el Director sanciona (anula la práctica) o archiva. */
@Component({
  selector: 'app-incidencias',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Incidencias y sanciones</h2>
    <p class="subtitulo-pagina">Reportes de supervisores y entidades (Art. 24, 26). La sanción anula la práctica (2.ª DCF).</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <div class="tarjeta">
      <app-buscador [tabla]="tabla" pista="Estudiante, código o descripción" />
      <table class="tabla">
        <thead><tr><th>Fecha</th><th>Estudiante</th><th>Tipo</th><th>Descripción</th><th>Estado</th></tr></thead>
        <tbody>
          @for (v of tabla.visibles(); track v.incidencia.id) {
            @let x = v.incidencia;
            <tr>
              <td>{{ x.fecha | date: 'dd/MM/yyyy' }}</td>
              <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.entidad }}</small></td>
              <td>{{ x.tipo === 'ABANDONO' ? 'Abandono' : 'Incidencia' }}<br /><small>por {{ x.reportadoPor }}</small></td>
              <td>{{ x.descripcion }}
                @if (x.resolucion) { <br /><small>Resolución: {{ x.resolucion }}</small> }
              </td>
              <td>
                @if (x.estado === 'ABIERTA' && esDirector) {
                  <div class="acciones">
                    <input [(ngModel)]="resolucion[x.id]" placeholder="Resolución" />
                    <button class="boton boton-chico boton-peligro" type="button" (click)="resolver(v, true)">Sancionar y anular</button>
                    <button class="boton boton-chico boton-secundario" type="button" (click)="resolver(v, false)">Archivar</button>
                  </div>
                } @else {
                  <span class="estado" [class.estado-error]="x.estado === 'SANCIONADA'" [class.estado-pendiente]="x.estado === 'ABIERTA'"
                        [class.estado-exito]="x.estado === 'ARCHIVADA'">{{ x.estado }}</span>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5"><small>No hay incidencias reportadas.</small></td></tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
  styles: `.acciones input { max-width: 180px; }`,
})
export class Incidencias {
  private readonly http = inject(HttpClient);
  protected readonly esDirector = inject(Sesion).roles.includes('DIRECTOR');
  protected readonly lista = signal<IncidenciaVista[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected resolucion: Record<number, string> = {};

  constructor() {
    this.cargar();
  }

  protected resolver(v: IncidenciaVista, sancionar: boolean): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/incidencias/${v.incidencia.id}/resolucion`,
      { sancionar, resolucion: this.resolucion[v.incidencia.id] ?? '' }).subscribe({
      next: () => { this.mensaje.set(sancionar ? `Práctica de ${v.practica.estudianteNombre} anulada.` : 'Incidencia archivada.'); this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo resolver.'),
    });
  }

  private cargar(): void {
    this.http.get<IncidenciaVista[]>(`${API_URL}/practicas/incidencias`).subscribe((l) => this.lista.set(l));
  }
}
