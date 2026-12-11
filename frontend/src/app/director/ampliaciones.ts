import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { Practica } from '../practica';
import { Ampliacion } from '../comision/cierres';

interface VistaAmpliacion { practica: Practica; ampliacion: Ampliacion; limiteOrdinario: string; }

/** CU-28: el Director resuelve la única ampliación de plazo del informe final (Art. 30). */
@Component({
  selector: 'app-ampliaciones',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Ampliaciones de plazo</h2>
    <p class="subtitulo-pagina">Art. 30: una sola ampliación de 30 días para presentar el informe final.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <div class="tarjeta">
      <app-buscador [tabla]="tabla" pista="Estudiante, código o entidad" />
      <table class="tabla">
        <thead><tr><th>Estudiante</th><th>Motivo</th><th>Solicitada</th><th>Plazo ordinario</th><th>Resolución</th></tr></thead>
        <tbody>
          @for (v of tabla.visibles(); track v.practica.id) {
            <tr>
              <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.codigoEstudiante }}</small></td>
              <td>{{ v.ampliacion.motivo }}</td>
              <td>{{ v.ampliacion.fechaSolicitud | date: 'dd/MM/yyyy' }}</td>
              <td>{{ v.limiteOrdinario | date: 'dd/MM/yyyy' }}</td>
              <td>
                @if (v.ampliacion.estado === 'PENDIENTE') {
                  <div class="acciones">
                    <input [(ngModel)]="texto[v.practica.id]" placeholder="Resolución (obligatoria si rechazas)" />
                    <button class="boton boton-chico" type="button" (click)="resolver(v, true)">Aprobar</button>
                    <button class="boton boton-chico boton-secundario" type="button" (click)="resolver(v, false)">Rechazar</button>
                  </div>
                } @else {
                  <span class="estado" [class.estado-exito]="v.ampliacion.estado === 'APROBADA'" [class.estado-error]="v.ampliacion.estado === 'RECHAZADA'">
                    {{ v.ampliacion.estado === 'APROBADA' ? 'Aprobada' : 'Rechazada' }}</span>
                  @if (v.ampliacion.resolucion) { <br /><small>{{ v.ampliacion.resolucion }}</small> }
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5"><small>No hay solicitudes de ampliación.</small></td></tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
  styles: `.acciones input { min-width: 200px; }`,
})
export class Ampliaciones {
  private readonly http = inject(HttpClient);
  protected readonly lista = signal<VistaAmpliacion[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected texto: Record<number, string> = {};

  constructor() {
    this.cargar();
  }

  protected resolver(v: VistaAmpliacion, aprobar: boolean): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/ampliaciones/${v.practica.id}/resolucion`, { aprobar, resolucion: this.texto[v.practica.id] ?? '' }).subscribe({
      next: () => { this.mensaje.set(`Ampliación ${aprobar ? 'aprobada' : 'rechazada'} para ${v.practica.estudianteNombre}.`); this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo resolver.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaAmpliacion[]>(`${API_URL}/practicas/ampliaciones`).subscribe((l) => this.lista.set(l));
  }
}
