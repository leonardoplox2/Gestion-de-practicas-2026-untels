import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Sesion } from './sesion';

@Component({
  selector: 'app-inicio',
  imports: [RouterLink],
  template: `
    <section class="bienvenida">
      <img src="escudo-untels.png" alt="" />
      <div>
        <h2 class="titulo-pagina">Hola, {{ sesion.nombre }}</h2>
        <p class="subtitulo-pagina">
          Ingresaste como <strong>{{ sesion.rolLegible }}</strong>. Elige qué deseas hacer.
        </p>
      </div>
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
    .bienvenida .subtitulo-pagina { margin: 0; }
    .accesos { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 1.25rem; }
    .acceso {
      display: flex; flex-direction: column; gap: 0.5rem;
      padding: 1.5rem; text-decoration: none; color: inherit;
      border-top: 4px solid var(--dorado);
      transition: transform 0.15s, box-shadow 0.15s;
    }
    .acceso:hover { transform: translateY(-2px); box-shadow: 0 8px 20px rgb(14 74 115 / 0.12); }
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
