import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { API_URL } from '../config';
import { ESTADO_LEGIBLE, Expediente, puedeCorregir } from '../expediente';
import { Practica } from '../practica';

/** CU-23 + CU-39: el estudiante presenta el informe final (F-06) y la declaración jurada. */
@Component({
  selector: 'app-presentar-informe',
  imports: [DatePipe, RouterLink],
  template: `
    <h2 class="titulo-pagina">Presentar informe final</h2>
    <p class="subtitulo-pagina">Sube tu informe con la estructura del Formato 06 y tu declaración jurada, ambos en PDF.</p>

    @if (expediente(); as e) {
      @if (!corrigiendo()) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera">
          <h3>Expediente N.° {{ e.id }}</h3>
          <span class="estado" [class.estado-exito]="e.estado === 'ENTREGADO'" [class.estado-pendiente]="e.estado !== 'ENTREGADO'">{{ estadoLegible[e.estado] }}</span>
        </header>
        <div class="tarjeta-cuerpo">
          <p>Presentaste tu informe el <strong>{{ e.fechaPresentacion | date: 'dd/MM/yyyy' }}</strong>.
            @switch (e.estado) {
              @case ('POR_ASIGNAR') { Fue derivado al Presidente de la Comisión, que asignará un docente revisor. }
              @case ('ENTREGADO') { La revisión terminó: descarga tu memorándum en <a routerLink="/mi-practica">Mi práctica</a>. }
              @case ('APROBADO') { El Presidente aprobó el memorándum; Secretaría te lo entregará pronto. }
              @default { Un docente revisor ya está evaluando tu informe. }
            }
          </p>
          @if (e.fueraDePlazo) {
            <p class="alerta">Se presentó fuera del plazo del Art. 29; la Comisión evaluará tu caso.</p>
          }
        </div>
      </article>
      }
    }
    @if (cargado() && !expediente() && !puedePresentar()) {
      @if (practica(); as p) {
        <p class="aviso">Podrás presentar tu informe final cuando tu práctica esté concluida, es decir, cuando la entidad
          emita tu certificado F-05 (Art. 29). Revisa tu avance en <a routerLink="/horas">Horas y actividades</a>.</p>
      } @else {
        <p class="aviso">Aún no tienes una práctica registrada. Empieza en <a routerLink="/solicitud">Carta de presentación</a>.</p>
      }
    }
    @if (cargado() && ((!expediente() && puedePresentar()) || corrigiendo())) {
      @if (corrigiendo()) {
        <p class="aviso">Tu informe fue observado. Sube la versión corregida: la revisará de nuevo la IA y el mismo docente,
          y el expediente anterior queda en tu historial.</p>
      }
      <form class="tarjeta" (submit)="enviar($event)">
        <header class="tarjeta-cabecera"><h3>{{ corrigiendo() ? 'Informe corregido' : 'Documentos' }}</h3></header>
        <div class="tarjeta-cuerpo campos">
          <label class="archivo">
            <span>Informe final (F-06) · PDF</span>
            <input type="file" accept="application/pdf" (change)="elegir($event, 'informe')" required />
          </label>
          <label class="archivo">
            <span>Declaración jurada · PDF</span>
            <input type="file" accept="application/pdf" (change)="elegir($event, 'declaracionJurada')" required />
          </label>
          <label class="juramento">
            <input type="checkbox" (change)="acepta.set($any($event.target).checked)" />
            Declaro bajo juramento que el informe es de mi autoría y que la información es veraz.
          </label>
          @if (error()) {
            <p class="alerta" role="alert">{{ error() }}</p>
          }
          <div>
            <button class="boton" type="submit" [disabled]="!listo() || enviando()">
              {{ enviando() ? 'Enviando…' : 'Presentar informe' }}
            </button>
          </div>
        </div>
      </form>
    }
  `,
  styles: `
    .campos { display: flex; flex-direction: column; gap: 1.25rem; }
    .archivo { display: flex; flex-direction: column; gap: 0.4rem; font-weight: 600; color: var(--azul-oscuro); }
    .archivo input {
      font: inherit; font-weight: 400; color: var(--texto);
      padding: 0.9rem; border: 1px dashed var(--azul); border-radius: 10px; background: #f6fafd;
    }
    .juramento { display: flex; gap: 0.6rem; align-items: flex-start; color: var(--texto); }
    .alerta { color: #9a2a1d; background: #fdecea; padding: 0.75rem 1rem; border-radius: 8px; margin: 0; }
    .boton:disabled { opacity: 0.5; cursor: not-allowed; }
  `,
})
export class PresentarInforme {
  private readonly http = inject(HttpClient);
  private readonly archivos: Partial<Record<'informe' | 'declaracionJurada', File>> = {};

  protected readonly estadoLegible = ESTADO_LEGIBLE;
  protected readonly expediente = signal<Expediente | null>(null);
  protected readonly cargado = signal(false);
  protected readonly practica = signal<Practica | null>(null);
  protected readonly puedePresentar = computed(() => this.practica()?.estado === 'CONCLUIDA');
  protected readonly corrigiendo = computed(() => puedeCorregir(this.expediente()));
  protected readonly acepta = signal(false);
  protected readonly elegidos = signal(0);
  protected readonly enviando = signal(false);
  protected readonly error = signal('');

  constructor() {
    this.http.get<Practica>(`${API_URL}/practicas/yo`).subscribe({ next: (p) => this.practica.set(p), error: () => {} });
    this.http.get<Expediente>(`${API_URL}/practicas/yo/expediente`).subscribe({
      next: (e) => {
        this.expediente.set(e);
        this.cargado.set(true);
      },
      error: () => this.cargado.set(true),
    });
  }

  protected listo(): boolean {
    return this.acepta() && this.elegidos() === 2;
  }

  protected elegir(evento: Event, campo: 'informe' | 'declaracionJurada'): void {
    const archivo = (evento.target as HTMLInputElement).files?.[0];
    if (archivo) this.archivos[campo] = archivo;
    else delete this.archivos[campo];
    this.elegidos.set(Object.keys(this.archivos).length);
  }

  protected enviar(evento: Event): void {
    evento.preventDefault();
    const datos = new FormData();
    datos.append('informe', this.archivos.informe!);
    datos.append('declaracionJurada', this.archivos.declaracionJurada!);
    this.enviando.set(true);
    this.error.set('');
    this.http.post<Expediente>(`${API_URL}/practicas/yo/expediente`, datos).subscribe({
      next: (e) => this.expediente.set(e),
      error: (r: HttpErrorResponse) => {
        this.error.set(r.error?.detail ?? 'No se pudo presentar el informe. Inténtalo de nuevo.');
        this.enviando.set(false);
      },
    });
  }
}
