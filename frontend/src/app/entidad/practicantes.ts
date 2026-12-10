import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { NOMBRE_ESTADO, claseEstado } from '../practica';
import { VistaPlaza } from '../plaza';

/** CU-12 (entidad receptora): practicantes de la entidad y registro de la carta de aceptación. */
@Component({
  selector: 'app-practicantes',
  imports: [DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Practicantes de mi entidad</h2>
    <p class="subtitulo-pagina">Registra la carta de aceptación de los estudiantes que verificó la Comisión.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (lista().length) {
      <div class="tarjeta">
        <table class="tabla">
          <thead><tr><th>Estudiante</th><th>Área</th><th>Periodo</th><th>Estado</th><th>Carta de aceptación</th></tr></thead>
          <tbody>
            @for (v of lista(); track v.practica.id) {
              <tr>
                <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.codigoEstudiante }}</small></td>
                <td>{{ v.plaza!.area }}</td>
                <td>{{ v.plaza!.fechaInicio | date: 'dd/MM/yy' }} – {{ v.plaza!.fechaFin | date: 'dd/MM/yy' }}</td>
                <td><span [class]="'estado ' + clase(v.practica.estado)">{{ nombre[v.practica.estado] }}</span></td>
                <td>
                  @if (v.practica.estado === 'EN_POSTULACION' && v.plaza!.entidadApta && v.plaza!.fechaCompromiso) {
                    <div class="acciones">
                      <input [(ngModel)]="numero[v.practica.id]" placeholder="N.° de carta" />
                      <input type="date" [(ngModel)]="fecha[v.practica.id]" aria-label="Fecha de la carta" />
                      <button class="boton boton-chico" type="button" (click)="aceptar(v)">Registrar</button>
                    </div>
                  } @else if (v.plaza!.numeroDocumento) {
                    <small>N.° {{ v.plaza!.numeroDocumento }}</small>
                  } @else {
                    <small>Esperando verificación y compromiso</small>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <p class="aviso">Tu entidad aún no tiene practicantes registrados.</p>
    }
  `,
  styles: `.acciones input { max-width: 150px; }`,
})
export class Practicantes {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly lista = signal<VistaPlaza[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected numero: Record<number, string> = {};
  protected fecha: Record<number, string> = {};

  constructor() {
    this.cargar();
  }

  protected aceptar(v: VistaPlaza): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/entidad/practicantes/${v.practica.id}/aceptacion`,
      { numero: this.numero[v.practica.id] ?? '', fecha: this.fecha[v.practica.id] || null }).subscribe({
      next: () => { this.mensaje.set(`Carta de aceptación registrada para ${v.practica.estudianteNombre}.`); this.cargar(); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo registrar.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaPlaza[]>(`${API_URL}/practicas/entidad/practicantes`).subscribe({
      next: (l) => this.lista.set(l),
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo cargar la lista.'),
    });
  }
}
