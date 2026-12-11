import { Component, computed, input, signal } from '@angular/core';

/** Filas por página en todas las tablas del sistema. */
export const POR_PAGINA = 30;

/** Junta los valores de texto y número de una fila (también los anidados) para buscar en ellos. */
function textoDe(valor: unknown): string {
  if (valor === null || valor === undefined) return '';
  if (typeof valor === 'object') return Object.values(valor).map(textoDe).join(' ');
  return String(valor);
}

/** Búsqueda y páginas de 30 sobre una lista que ya está en el navegador. */
export class Paginado<T> {
  readonly filtro = signal('');
  readonly actual = signal(1);
  readonly filtradas = computed(() => {
    const f = this.filtro().trim().toLowerCase();
    const todas = this.fuente();
    return f ? todas.filter((x) => textoDe(x).toLowerCase().includes(f)) : todas;
  });
  readonly paginas = computed(() => Math.max(1, Math.ceil(this.filtradas().length / POR_PAGINA)));
  readonly pagina = computed(() => Math.min(this.actual(), this.paginas()));
  readonly visibles = computed(() => {
    const desde = (this.pagina() - 1) * POR_PAGINA;
    return this.filtradas().slice(desde, desde + POR_PAGINA);
  });

  constructor(private readonly fuente: () => T[]) {}

  buscar(texto: string): void {
    this.filtro.set(texto);
    this.actual.set(1);
  }

  irA(n: number): void {
    this.actual.set(Math.min(Math.max(1, n), this.paginas()));
  }
}

/** Buscador que va arriba de una tabla. */
@Component({
  selector: 'app-buscador',
  template: `
    <div class="tarjeta-cuerpo buscador">
      <label>Buscar
        <input type="search" [value]="tabla().filtro()" (input)="tabla().buscar($any($event.target).value)" [placeholder]="pista()" />
      </label>
      <small>{{ tabla().filtradas().length }} resultado(s)</small>
    </div>
  `,
  styles: `
    .buscador { display: flex; gap: 1rem; align-items: end; justify-content: space-between; }
    .buscador label { flex: 1; max-width: 420px; }
  `,
})
export class Buscador {
  readonly tabla = input.required<Paginado<unknown>>();
  readonly pista = input('Nombre, código, entidad…');
}

/** Botones Anterior / Siguiente que van debajo de una tabla; no se muestran si cabe en una página. */
@Component({
  selector: 'app-paginas',
  template: `
    @if (tabla().paginas() > 1) {
      <nav class="tarjeta-cuerpo paginacion" aria-label="Páginas">
        <button class="boton boton-chico" type="button" [disabled]="tabla().pagina() === 1" (click)="tabla().irA(tabla().pagina() - 1)">Anterior</button>
        <span>Página {{ tabla().pagina() }} de {{ tabla().paginas() }}</span>
        <button class="boton boton-chico" type="button" [disabled]="tabla().pagina() === tabla().paginas()" (click)="tabla().irA(tabla().pagina() + 1)">Siguiente</button>
      </nav>
    }
  `,
  styles: `.paginacion { display: flex; gap: 1rem; align-items: center; justify-content: center; }`,
})
export class Paginas {
  readonly tabla = input.required<Paginado<unknown>>();
}
