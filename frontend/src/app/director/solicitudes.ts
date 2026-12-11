import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { NOMBRE_ESTADO, claseEstado } from '../practica';
import { VistaSolicitud } from '../estudiante/solicitud';

/** CU-04 a CU-07: el Director evalúa las solicitudes de carta; las de más de 48 h salen marcadas. */
@Component({
  selector: 'app-solicitudes-director',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Solicitudes de carta de presentación</h2>
    <p class="subtitulo-pagina">Aprueba para emitir la carta F-01 o observa la solicitud. Plazo: 48 horas (Art. 18).</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (solicitudes().length) {
      <div class="tarjeta">
        <app-buscador [tabla]="tabla" pista="Estudiante, código o entidad" />
        <table class="tabla">
          <thead><tr><th>Estudiante</th><th>Ciclos / créditos</th><th>Entidad</th><th>Solicitada</th><th>Estado</th><th>Acción</th></tr></thead>
          <tbody>
            @for (v of tabla.visibles(); track v.practica.id) {
              <tr>
                <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.codigoEstudiante }}</small></td>
                <td>{{ v.solicitud.ciclosAprobados }} / {{ v.solicitud.creditos }}</td>
                <td>{{ v.practica.entidad ?? '—' }}</td>
                <td>
                  {{ v.solicitud.fechaSolicitud | date: 'dd/MM/yyyy HH:mm' }}
                  @if (v.vencida) { <br /><span class="estado estado-error">Más de 48 h</span> }
                </td>
                <td>
                  <span [class]="'estado ' + clase(v.practica.estado)">{{ nombre[v.practica.estado] }}</span>
                  @if (v.solicitud.numeroCarta) { <br /><small>Carta {{ v.solicitud.numeroCarta }}</small> }
                </td>
                <td>
                  @if (v.practica.estado === 'SOLICITADA') {
                    <div class="acciones">
                      <button class="boton boton-chico" type="button" (click)="aprobar(v)">Aprobar y emitir carta</button>
                      <input [(ngModel)]="motivos[v.practica.id]" placeholder="Motivo de la observación" [attr.aria-label]="'Motivo para ' + v.practica.estudianteNombre" />
                      <button class="boton boton-chico boton-secundario" type="button" (click)="observar(v)">Observar</button>
                    </div>
                  } @else if (v.practica.estado === 'SOLICITUD_OBSERVADA') {
                    <small>Esperando que el estudiante subsane: {{ v.solicitud.observacion }}</small>
                  } @else { <small>—</small> }
                </td>
              </tr>
            }
          </tbody>
        </table>
        <app-paginas [tabla]="tabla" />
      </div>
    } @else {
      <p class="aviso">No hay solicitudes registradas.</p>
    }
  `,
  styles: `.acciones input { min-width: 180px; }`,
})
export class SolicitudesDirector {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly solicitudes = signal<VistaSolicitud[]>([]);
  protected readonly tabla = new Paginado(() => this.solicitudes());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected motivos: Record<number, string> = {};

  constructor() {
    this.cargar();
  }

  protected aprobar(v: VistaSolicitud): void {
    this.accion(`${API_URL}/practicas/solicitudes/${v.practica.id}/aprobacion`, {},
      `Carta emitida para ${v.practica.estudianteNombre}.`);
  }

  protected observar(v: VistaSolicitud): void {
    this.accion(`${API_URL}/practicas/solicitudes/${v.practica.id}/observacion`, { motivo: this.motivos[v.practica.id] ?? '' },
      `Solicitud de ${v.practica.estudianteNombre} observada.`);
  }

  private accion(url: string, cuerpo: object, ok: string): void {
    this.error.set('');
    this.http.post(url, cuerpo).subscribe({
      next: () => { this.mensaje.set(ok); this.cargar(); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo completar la acción.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaSolicitud[]>(`${API_URL}/practicas/solicitudes`).subscribe({
      next: (l) => this.solicitudes.set(l),
      error: () => this.error.set('No se pudo cargar la bandeja.'),
    });
  }
}
