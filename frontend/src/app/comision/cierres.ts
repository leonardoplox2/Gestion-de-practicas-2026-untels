import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { NOMBRE_ESTADO, Practica, claseEstado, descargar } from '../practica';
import { Sesion } from '../sesion';

export interface Cierre {
  practicaId: number; expedienteId: number; numeroDictamen: string; fechaDictamen: string;
  numeroConstancia: string | null; fechaConstancia: string | null;
}
export interface Ampliacion {
  practicaId: number; motivo: string; fechaSolicitud: string; estado: 'PENDIENTE' | 'APROBADA' | 'RECHAZADA';
  resolucion: string | null; fechaResolucion: string | null;
}
export interface VistaCierre {
  practica: Practica; fechaLimite: string | null; ampliacion: Ampliacion | null; presentoInforme: boolean;
  expedienteId: number | null; estadoExpediente: string | null; resultado: string | null; cierre: Cierre | null;
}

/** CU-29 (dictamen del Presidente) y CU-30 (constancia del Director). */
@Component({
  selector: 'app-cierres',
  imports: [Buscador, Paginas, DatePipe],
  template: `
    <h2 class="titulo-pagina">Dictámenes y constancias</h2>
    <p class="subtitulo-pagina">Prácticas con informe final conforme y entregado. El Presidente dictamina (Art. 10) y el Director emite la constancia (Art. 32).</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <div class="tarjeta">
      <app-buscador [tabla]="tabla" pista="Estudiante, código o entidad" />
      <table class="tabla">
        <thead><tr><th>Estudiante</th><th>Entidad</th><th>Expediente</th><th>Dictamen</th><th>Constancia</th></tr></thead>
        <tbody>
          @for (v of tabla.visibles(); track v.practica.id) {
            <tr>
              <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.codigoEstudiante }}</small></td>
              <td>{{ v.practica.entidad }}</td>
              <td>N.° {{ v.expedienteId }}<br /><span class="estado estado-exito">Conforme</span></td>
              <td>
                @if (v.cierre) {
                  <small>N.° {{ v.cierre.numeroDictamen }}<br />{{ v.cierre.fechaDictamen | date: 'dd/MM/yyyy' }}</small><br />
                  <button class="boton boton-chico boton-secundario" type="button" (click)="pdf(v, 'dictamen')">PDF</button>
                } @else if (esPresidente) {
                  <button class="boton boton-chico" type="button" (click)="accion(v, 'dictamen')">Emitir dictamen</button>
                } @else { <small>Pendiente del Presidente</small> }
              </td>
              <td>
                @if (v.cierre?.numeroConstancia) {
                  <small>N.° {{ v.cierre?.numeroConstancia }}</small><br />
                  <button class="boton boton-chico boton-secundario" type="button" (click)="pdf(v, 'constancia')">PDF</button>
                } @else if (v.cierre && esDirector) {
                  <button class="boton boton-chico" type="button" (click)="accion(v, 'constancia')">Emitir constancia</button>
                } @else { <small>{{ v.cierre ? 'Pendiente del Director' : '—' }}</small> }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5"><small>No hay prácticas con informe conforme entregado.</small></td></tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
})
export class Cierres {
  private readonly http = inject(HttpClient);
  private readonly roles = inject(Sesion).roles;
  protected readonly esPresidente = this.roles.includes('PRESIDENTE_COMISION');
  protected readonly esDirector = this.roles.includes('DIRECTOR');
  protected readonly lista = signal<VistaCierre[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;

  constructor() {
    this.cargar();
  }

  protected accion(v: VistaCierre, tipo: 'dictamen' | 'constancia'): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/cierres/${v.practica.id}/${tipo}`, {}).subscribe({
      next: () => { this.mensaje.set(`${tipo === 'dictamen' ? 'Dictamen emitido' : 'Constancia emitida'} para ${v.practica.estudianteNombre}.`); this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo emitir.'),
    });
  }

  protected pdf(v: VistaCierre, tipo: 'dictamen' | 'constancia'): void {
    this.http.get(`${API_URL}/practicas/cierres/${v.practica.id}/${tipo}`, { responseType: 'blob' })
      .subscribe((p) => descargar(p, `${tipo}-${v.practica.codigoEstudiante}.pdf`));
  }

  private cargar(): void {
    this.http.get<VistaCierre[]>(`${API_URL}/practicas/cierres`).subscribe((l) => this.lista.set(l));
  }
}
