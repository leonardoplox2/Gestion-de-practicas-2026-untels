import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { NOMBRE_ESTADO, claseEstado } from '../practica';
import { Seguimiento, porcentaje } from '../seguimiento';

/** CU-18 (monitoreo) y CU-20 (incidencia o abandono): prácticas que supervisa el docente. */
@Component({
  selector: 'app-supervision',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Prácticas que superviso</h2>
    <p class="subtitulo-pagina">Sigue las horas de tus practicantes, registra monitoreos y reporta incidencias (Art. 11, 23, 24).</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (lista().length) {
      <div class="tarjeta">
        <app-buscador [tabla]="tabla" pista="Estudiante, código o entidad" />
        <table class="tabla">
          <thead><tr><th>Estudiante</th><th>Entidad</th><th>Horas</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            @for (s of tabla.visibles(); track s.avance.practica.id) {
              @let p = s.avance.practica;
              <tr>
                <td>{{ p.estudianteNombre }}<br /><small>{{ p.codigoEstudiante }}</small></td>
                <td>{{ p.entidad }}</td>
                <td>{{ s.avance.total }} / {{ s.avance.horasMinimas }} h<div class="barra"><span [style.width.%]="pct(s.avance)"></span></div></td>
                <td><span [class]="'estado ' + clase(p.estado)">{{ nombre[p.estado] }}</span></td>
                <td><button class="boton boton-chico boton-secundario" type="button" (click)="abierta.set(abierta() === p.id ? 0 : p.id)">
                  {{ abierta() === p.id ? 'Cerrar' : 'Ver detalle' }}</button></td>
              </tr>
              @if (abierta() === p.id) {
                <tr class="detalle"><td colspan="5">
                  <h4>Monitoreos</h4>
                  @for (m of s.monitoreos; track m.id) {
                    <p><strong>{{ m.fecha | date: 'dd/MM/yyyy' }} · {{ m.modalidad }}:</strong> {{ m.observacion }}</p>
                  } @empty { <p><small>Sin monitoreos registrados.</small></p> }
                  @if (p.estado === 'EN_CURSO') {
                    <div class="formulario">
                      <label>Fecha <input type="date" [(ngModel)]="m.fecha" /></label>
                      <label>Modalidad
                        <select [(ngModel)]="m.modalidad"><option>Visita</option><option>Reunión virtual</option><option>Llamada</option></select>
                      </label>
                      <label class="ancho">Observación <textarea [(ngModel)]="m.observacion" maxlength="1000"></textarea></label>
                      <div><button class="boton boton-chico" type="button" (click)="monitorear(p.id)">Registrar monitoreo</button></div>
                    </div>
                    <h4 class="seccion">Reportar incidencia</h4>
                    <div class="formulario">
                      <label>Tipo <select [(ngModel)]="i.tipo"><option value="INCIDENCIA">Incidencia</option><option value="ABANDONO">Abandono</option></select></label>
                      <label class="ancho">Descripción <textarea [(ngModel)]="i.descripcion" maxlength="1000"></textarea></label>
                      <div><button class="boton boton-chico boton-peligro" type="button" (click)="reportar(p.id)">Reportar al Director</button></div>
                    </div>
                  }
                  @for (x of s.incidencias; track x.id) {
                    <p><small>{{ x.fecha | date: 'dd/MM/yyyy' }} · {{ x.tipo }} · {{ x.estado }}: {{ x.descripcion }}</small></p>
                  }
                  <h4 class="seccion">Últimos registros de horas</h4>
                  @for (r of s.avance.registros.slice(0, 5); track r.id) {
                    <p><small>{{ r.fecha | date: 'dd/MM' }} · {{ r.horas }} h · {{ r.actividad }}</small></p>
                  }
                </td></tr>
              }
            }
          </tbody>
        </table>
        <app-paginas [tabla]="tabla" />
      </div>
    } @else {
      <p class="aviso">No tienes prácticas asignadas para supervisar.</p>
    }
  `,
  styles: `h4 { margin: 0 0 0.5rem; color: var(--azul-oscuro); } .detalle p { margin: 0.25rem 0; }`,
})
export class Supervision {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly pct = porcentaje;
  protected readonly lista = signal<Seguimiento[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly abierta = signal(0);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected m = { fecha: new Date().toISOString().slice(0, 10), modalidad: 'Visita', observacion: '' };
  protected i = { tipo: 'INCIDENCIA', descripcion: '' };

  constructor() {
    this.cargar();
  }

  protected monitorear(id: number): void {
    this.enviar(`${API_URL}/practicas/supervision/${id}/monitoreos`, this.m, 'Monitoreo registrado.', () => (this.m.observacion = ''));
  }

  protected reportar(id: number): void {
    this.enviar(`${API_URL}/practicas/supervision/${id}/incidencias`, this.i, 'Incidencia reportada al Director de Escuela.', () => (this.i.descripcion = ''));
  }

  private enviar(url: string, cuerpo: object, ok: string, limpiar: () => void): void {
    this.error.set('');
    this.http.post(url, cuerpo).subscribe({
      next: () => { this.mensaje.set(ok); limpiar(); this.cargar(); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo registrar.'),
    });
  }

  private cargar(): void {
    this.http.get<Seguimiento[]>(`${API_URL}/practicas/supervision`).subscribe({
      next: (l) => this.lista.set(l),
      error: () => this.error.set('No se pudo cargar la lista.'),
    });
  }
}
