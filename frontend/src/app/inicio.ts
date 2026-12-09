import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Llama } from './llama';
import { Sesion } from './sesion';

@Component({
  selector: 'app-inicio',
  imports: [RouterLink, Llama],
  template: `
    <section class="bienvenida">
      <img src="escudo-untels.png" alt="" />
      <div class="saludo">
        <h2 class="titulo-pagina">Hola, {{ sesion.nombre }}</h2>
        <p class="subtitulo-pagina">
          Ingresaste como <strong>{{ sesion.rolLegible }}</strong>. Elige qué deseas hacer.
        </p>
      </div>
      <app-llama title="¡Hola! Soy la llama de la UNTELS" />
    </section>

    <div class="accesos">
      @for (opcion of sesion.menu; track opcion.ruta) {
        <a class="tarjeta acceso" [routerLink]="opcion.ruta">
          <span class="acceso-icono">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path [attr.d]="opcion.icono" /></svg>
          </span>
          <strong>{{ opcion.etiqueta }}</strong>
          <span>{{ opcion.descripcion }}</span>
        </a>
      } @empty {
        <p class="aviso">Tu usuario no tiene un rol del sistema. Consulta con el administrador.</p>
      }
    </div>
  `,
  styles: `
    .bienvenida { display: flex; align-items: center; gap: 1.25rem; margin-bottom: 1.75rem; }
    .bienvenida img { height: 84px; }
    .saludo { flex: 1; }
    .bienvenida .subtitulo-pagina { margin: 0; }
    .accesos { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 1.25rem; }
    .acceso {
      display: flex; flex-direction: column; gap: 0.5rem;
      padding: 1.5rem; text-decoration: none; color: inherit;
      border-top: 4px solid var(--dorado);
      position: relative; overflow: hidden;
      transition: transform 0.2s, box-shadow 0.2s;
    }
    .acceso:hover { transform: translateY(-4px); box-shadow: 0 12px 26px rgb(14 74 115 / 0.16); }
    .acceso:hover .acceso-icono { animation: rebote 0.6s; background: var(--azul); color: #fff; }
    .acceso-icono { transition: background 0.2s, color 0.2s; }
    .acceso-icono path { stroke-dasharray: 80; stroke-dashoffset: 80; animation: trazar 1s ease-out calc(var(--base) + 0.4s) forwards; }
    .acceso:nth-child(2) { animation-delay: calc(var(--base) + 0.2s); }
    .acceso:nth-child(3) { animation-delay: calc(var(--base) + 0.3s); }
    .acceso:nth-child(n+4) { animation-delay: calc(var(--base) + 0.4s); }
    .acceso { animation: entrar 0.5s ease-out calc(var(--base) + 0.1s) both; }
    .bienvenida img { animation: girar-escudo 0.8s ease-out var(--base) both; }
    @keyframes rebote { 30% { transform: translateY(-6px) rotate(-6deg); } 60% { transform: translateY(0) rotate(4deg); } }
    @keyframes trazar { to { stroke-dashoffset: 0; } }
    @keyframes entrar { from { opacity: 0; transform: translateY(18px); } }
    @keyframes girar-escudo { from { opacity: 0; transform: rotateY(90deg) scale(0.6); } }
    .acceso strong { color: var(--azul-oscuro); font-size: 1.05rem; }
    .acceso span:last-child { color: var(--texto-suave); font-size: 0.9rem; }
    .acceso-icono {
      width: 44px; height: 44px; border-radius: 10px;
      display: grid; place-items: center; background: #e6f0f8; color: var(--azul);
    }
    .acceso-icono svg { width: 24px; height: 24px; fill: none; stroke: currentColor; stroke-width: 1.8; stroke-linecap: round; stroke-linejoin: round; }
  `,
})
export class Inicio {
  protected readonly sesion = inject(Sesion);
}
