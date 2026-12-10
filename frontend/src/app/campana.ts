import { Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { API_URL } from './config';

interface Notificacion { id: number; mensaje: string; fecha: string; leida: boolean; }
interface Bandeja { sinLeer: number; notificaciones: Notificacion[]; }

/** CU-34: campana de la cabecera con los avisos del usuario, de sus roles y de su entidad. */
@Component({
  selector: 'app-campana',
  imports: [DatePipe],
  host: { '(document:keydown.escape)': 'abierta.set(false)' },
  template: `
    <button type="button" class="campana" [attr.aria-expanded]="abierta()" aria-haspopup="true"
            [attr.aria-label]="'Notificaciones' + (bandeja().sinLeer ? ', ' + bandeja().sinLeer + ' sin leer' : '')"
            (click)="alternar()">
      <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 16V11a6 6 0 1112 0v5l2 2H4zM10 20a2 2 0 004 0" /></svg>
      @if (bandeja().sinLeer) { <span class="contador">{{ bandeja().sinLeer > 9 ? '9+' : bandeja().sinLeer }}</span> }
    </button>
    @if (abierta()) {
      <div class="panel" role="dialog" aria-label="Notificaciones">
        <div class="panel-cabecera">
          <strong>Notificaciones</strong>
          @if (bandeja().sinLeer) { <button type="button" class="enlace" (click)="marcarLeidas()">Marcar todas como leídas</button> }
        </div>
        <ul>
          @for (n of bandeja().notificaciones; track n.id) {
            <li [class.nueva]="!n.leida"><span>{{ n.mensaje }}</span><small>{{ n.fecha | date: 'dd/MM/yyyy HH:mm' }}</small></li>
          } @empty {
            <li><small>No tienes notificaciones.</small></li>
          }
        </ul>
      </div>
    }
  `,
  styles: `
    :host { position: relative; }
    .campana { position: relative; width: 40px; height: 40px; border-radius: 50%; border: 1px solid var(--borde);
      background: #fff; display: grid; place-items: center; cursor: pointer; }
    .campana:hover { border-color: var(--azul); }
    .campana svg { width: 20px; height: 20px; fill: none; stroke: var(--azul-oscuro); stroke-width: 1.8; stroke-linecap: round; stroke-linejoin: round; }
    .contador { position: absolute; top: -4px; right: -4px; min-width: 18px; height: 18px; padding: 0 4px; border-radius: 9px;
      background: #c0392b; color: #fff; font-size: 0.7rem; font-weight: 700; display: grid; place-items: center; }
    .panel { position: absolute; right: 0; top: 48px; width: min(380px, 90vw); max-height: 420px; overflow-y: auto; z-index: 20;
      background: #fff; border: 1px solid var(--borde); border-radius: 10px; box-shadow: 0 10px 30px rgb(0 0 0 / 0.15); }
    .panel-cabecera { display: flex; justify-content: space-between; align-items: center; padding: 0.75rem 1rem; border-bottom: 1px solid var(--borde); }
    .enlace { background: none; border: 0; color: var(--azul); cursor: pointer; font: inherit; font-size: 0.8rem; }
    ul { list-style: none; margin: 0; padding: 0; }
    li { padding: 0.65rem 1rem; border-bottom: 1px solid var(--borde); display: flex; flex-direction: column; gap: 0.2rem; font-size: 0.85rem; }
    li small { color: var(--texto-suave); font-size: 0.75rem; }
    li.nueva { background: #eef5fb; border-left: 3px solid var(--dorado); }
  `,
})
export class Campana {
  private readonly http = inject(HttpClient);
  protected readonly bandeja = signal<Bandeja>({ sinLeer: 0, notificaciones: [] });
  protected readonly abierta = signal(false);

  constructor() {
    this.cargar();
    const cada = setInterval(() => this.cargar(), 60_000);
    inject(DestroyRef).onDestroy(() => clearInterval(cada));
  }

  protected alternar(): void {
    this.abierta.update((a) => !a);
    if (this.abierta()) this.cargar();
  }

  protected marcarLeidas(): void {
    this.http.post<Bandeja>(`${API_URL}/practicas/notificaciones/lectura`, {}).subscribe((b) => this.bandeja.set(b));
  }

  private cargar(): void {
    this.http.get<Bandeja>(`${API_URL}/practicas/notificaciones`).subscribe({ next: (b) => this.bandeja.set(b), error: () => {} });
  }
}
