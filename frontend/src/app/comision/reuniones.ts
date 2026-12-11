import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { Sesion } from '../sesion';

interface Reunion { id: number; fechaHora: string; lugar: string; agenda: string; convocadoPor: string; }

/** CU-19: la Comisión convoca reuniones de docentes supervisores; los docentes las consultan. */
@Component({
  selector: 'app-reuniones',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Reuniones de supervisores</h2>
    <p class="subtitulo-pagina">Coordinación de la supervisión de prácticas (Art. 12, 23).</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (puedeConvocar) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera"><h3>Convocar reunión</h3></header>
        <div class="tarjeta-cuerpo">
          <form class="formulario" (ngSubmit)="convocar()">
            <label>Fecha y hora <input type="datetime-local" [(ngModel)]="r.fechaHora" name="fecha" required /></label>
            <label>Lugar <input [(ngModel)]="r.lugar" name="lugar" maxlength="200" required placeholder="Sala de sesiones o enlace" /></label>
            <label class="ancho">Agenda <textarea [(ngModel)]="r.agenda" name="agenda" maxlength="1000" required></textarea></label>
            <div><button class="boton" type="submit">Convocar a los docentes</button></div>
          </form>
        </div>
      </article>
    }

    <div class="tarjeta seccion">
      <app-buscador [tabla]="tabla" pista="Lugar o agenda" />
      <table class="tabla">
        <thead><tr><th>Fecha</th><th>Lugar</th><th>Agenda</th></tr></thead>
        <tbody>
          @for (x of tabla.visibles(); track x.id) {
            <tr><td>{{ x.fechaHora | date: 'dd/MM/yyyy HH:mm' }}</td><td>{{ x.lugar }}</td><td>{{ x.agenda }}</td></tr>
          } @empty {
            <tr><td colspan="3"><small>No hay reuniones convocadas.</small></td></tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
})
export class Reuniones {
  private readonly http = inject(HttpClient);
  protected readonly puedeConvocar = inject(Sesion).roles.some((r) => r === 'COMISION' || r === 'PRESIDENTE_COMISION');
  protected readonly lista = signal<Reunion[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected r = { fechaHora: '', lugar: '', agenda: '' };

  constructor() {
    this.cargar();
  }

  protected convocar(): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/reuniones`, { ...this.r, fechaHora: this.r.fechaHora ? this.r.fechaHora + ':00' : null }).subscribe({
      next: () => { this.mensaje.set('Reunión convocada; se notificó a los docentes.'); this.r = { fechaHora: '', lugar: '', agenda: '' }; this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo convocar.'),
    });
  }

  private cargar(): void {
    this.http.get<Reunion[]>(`${API_URL}/practicas/reuniones`).subscribe((l) => this.lista.set(l));
  }
}
