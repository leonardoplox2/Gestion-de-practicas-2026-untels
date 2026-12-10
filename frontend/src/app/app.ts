import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Campana } from './campana';
import { Constelaciones } from './constelaciones';
import { Sesion } from './sesion';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Constelaciones, Campana],
  host: { '(document:pointerdown)': 'onda($event)' },
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly sesion = inject(Sesion);
  protected readonly anio = new Date().getFullYear();
  /** Solo la primera carga espera a la cortina; luego cada pantalla entra enseguida. */
  protected readonly inicial = signal(true);

  constructor() {
    setTimeout(() => this.inicial.set(false), 2500);
  }

  /** Onda que sale desde donde se hace clic en cualquier botón (como en el login). */
  protected onda(e: PointerEvent): void {
    const boton = (e.target as HTMLElement).closest<HTMLElement>('.boton, .boton-salir, .lateral a, .acceso');
    if (!boton) return;
    const r = boton.getBoundingClientRect(), d = Math.max(r.width, r.height);
    const o = document.createElement('span');
    o.className = 'onda';
    Object.assign(o.style, { width: `${d}px`, height: `${d}px`, left: `${e.clientX - r.left - d / 2}px`, top: `${e.clientY - r.top - d / 2}px` });
    boton.appendChild(o);
    setTimeout(() => o.remove(), 650);
  }
}
