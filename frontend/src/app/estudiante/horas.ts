import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { descargar } from '../practica';
import { Avance, porcentaje } from '../seguimiento';

/** CU-16 «include» CU-17: el estudiante registra sus horas y actividades. */
@Component({
  selector: 'app-horas',
  imports: [Buscador, Paginas, DatePipe, FormsModule, RouterLink],
  template: `
    <h2 class="titulo-pagina">Horas y actividades</h2>
    <p class="subtitulo-pagina">Registra cada día de práctica. Art. 21: máximo {{ a()?.horasMaxDia ?? 6 }} h por día y {{ a()?.horasMaxSemana ?? 30 }} h por semana.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (a(); as av) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera">
          <h3>{{ av.total }} de {{ av.horasMinimas }} h</h3>
          <span class="estado" [class.estado-exito]="av.total >= av.horasMinimas" [class.estado-pendiente]="av.total < av.horasMinimas">
            {{ av.certificada ? 'Certificada' : av.total >= av.horasMinimas ? 'Horas completas' : 'En progreso' }}
          </span>
        </header>
        <div class="tarjeta-cuerpo">
          <div class="barra" role="progressbar" [attr.aria-valuenow]="av.total" [attr.aria-valuemax]="av.horasMinimas"><span [style.width.%]="pct(av)"></span></div>
          @if (av.certificada) {
            <div class="acciones seccion">
              <button class="boton" type="button" (click)="certificado()">Descargar certificado F-05</button>
            </div>
          } @else if (av.practica.estado === 'EN_CURSO') {
            <form class="formulario seccion" (ngSubmit)="registrar()">
              <label>Fecha <input type="date" [(ngModel)]="fecha" name="fecha" required /></label>
              <label>Horas <input type="number" min="1" [max]="av.horasMaxDia" [(ngModel)]="horas" name="horas" required /></label>
              <label class="ancho">Actividades del día <textarea [(ngModel)]="actividad" name="actividad" maxlength="500" required></textarea></label>
              <div><button class="boton" type="submit">Registrar</button></div>
            </form>
          } @else {
            <p class="seccion">Podrás registrar horas cuando tu práctica esté en curso.</p>
          }
        </div>
      </article>

      @if (av.registros.length) {
        <div class="tarjeta seccion">
          <app-buscador [tabla]="tabla" pista="Fecha o actividad" />
          <table class="tabla">
            <thead><tr><th>Fecha</th><th>Horas</th><th>Actividades</th></tr></thead>
            <tbody>
              @for (r of tabla.visibles(); track r.id) {
                <tr><td>{{ r.fecha | date: 'EEE dd/MM/yyyy' }}</td><td>{{ r.horas }} h</td><td>{{ r.actividad }}</td></tr>
              }
            </tbody>
          </table>
          <app-paginas [tabla]="tabla" />
        </div>
      }
    } @else if (sinPractica()) {
      <p class="aviso">Aún no tienes una práctica en curso. Empieza en <a routerLink="/solicitud">Carta de presentación</a>.</p>
    } @else if (!error()) {
      <p class="aviso">Cargando…</p>
    }
  `,
})
export class Horas {
  private readonly http = inject(HttpClient);
  protected readonly a = signal<Avance | null>(null);
  protected readonly tabla = new Paginado(() => this.a()?.registros ?? []);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected readonly sinPractica = signal(false);
  protected readonly pct = porcentaje;
  protected fecha = new Date().toISOString().slice(0, 10);
  protected horas = 6;
  protected actividad = '';

  constructor() {
    this.http.get<Avance>(`${API_URL}/practicas/yo/horas`).subscribe({
      next: (a) => this.a.set(a),
      error: () => this.sinPractica.set(true),
    });
  }

  protected registrar(): void {
    this.error.set('');
    this.http.post<Avance>(`${API_URL}/practicas/yo/horas`, { fecha: this.fecha, horas: this.horas, actividad: this.actividad }).subscribe({
      next: (a) => { this.a.set(a); this.actividad = ''; this.mensaje.set(`Registrado. Llevas ${a.total} h.`); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo registrar.'),
    });
  }

  protected certificado(): void {
    this.http.get(`${API_URL}/practicas/yo/certificado`, { responseType: 'blob' }).subscribe((pdf) => descargar(pdf, 'certificado-practicas.pdf'));
  }
}
