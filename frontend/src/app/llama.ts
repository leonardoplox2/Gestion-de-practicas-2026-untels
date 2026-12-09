import { Component, ElementRef, inject, signal } from '@angular/core';

/** La llama del login: sigue el cursor con la mirada y saluda al pasar el mouse. */
@Component({
  selector: 'app-llama',
  host: { '(document:mousemove)': 'mirar($event)' },
  template: `
    <svg viewBox="0 0 120 110" aria-hidden="true">
      <path class="oreja" d="M36 30 C30 14 32 4 38 2 C44 6 46 18 44 32 Z"/>
      <path class="oreja derecha" d="M84 30 C90 14 88 4 82 2 C76 6 74 18 76 32 Z"/>
      <path class="oreja-dentro" d="M38 26 C35 16 36 9 38.5 7 C41 10 42 18 41.5 27 Z"/>
      <path class="oreja-dentro derecha" d="M82 26 C85 16 84 9 81.5 7 C79 10 78 18 78.5 27 Z"/>
      <path class="pompon derecha" d="M82 2 C86 -2 92 0 90 5 C94 6 92 12 87 10 C85 13 80 11 81 7 Z"/>
      <path class="cuello" d="M38 110 C36 90 40 76 46 70 L74 70 C80 76 84 90 82 110 Z"/>
      <path class="cabeza" d="M30 48 C30 30 42 22 60 22 C78 22 90 30 90 48 C90 66 78 76 60 76 C42 76 30 66 30 48 Z"/>
      <path class="flequillo" d="M44 26 C48 16 54 20 56 14 C60 20 64 14 68 20 C72 16 76 22 76 28 C68 30 52 30 44 26 Z"/>
      <ellipse class="hocico" cx="60" cy="62" rx="15" ry="11"/>
      <path class="trazo" d="M55 58 Q60 61 65 58"/>
      <path class="trazo" d="M54 66 Q60 70 66 66"/>
      <circle class="ojo" cx="46" cy="46" r="7.5"/><circle class="ojo" cx="74" cy="46" r="7.5"/>
      <g [attr.transform]="pupilas()">
        <circle class="pupila" cx="46" cy="46" r="4.2"/><circle class="pupila" cx="74" cy="46" r="4.2"/>
        <circle class="brillo" cx="47.5" cy="44.3" r="1.3"/><circle class="brillo" cx="75.5" cy="44.3" r="1.3"/>
      </g>
      <circle class="mejilla" cx="38" cy="58" r="4"/><circle class="mejilla" cx="82" cy="58" r="4"/>
      <path class="chalina" d="M42 78 L78 78 L76 88 L44 88 Z"/>
      <path class="franja" d="M43 82 L77 82"/>
    </svg>
  `,
  styles: `
    :host { display: block; width: 92px; height: 84px; flex: none; }
    svg { width: 100%; height: 100%; overflow: visible; animation: subir 0.8s cubic-bezier(.3, 1.6, .5, 1) 0.5s both; }
    @keyframes subir { from { opacity: 0; transform: translateY(24px) scale(0.85); } }
    .oreja, .cabeza, .cuello { fill: #f6efe2; stroke: #d9c7a5; stroke-width: 1.5; }
    .oreja-dentro { fill: #e8b8a8; }
    .flequillo { fill: #fffaf0; stroke: #d9c7a5; stroke-width: 1.2; }
    .pompon { fill: var(--dorado); }
    .hocico { fill: #fffaf0; stroke: #e3d4b8; stroke-width: 1.2; }
    .trazo { fill: none; stroke: #5b4a3a; stroke-width: 1.8; stroke-linecap: round; }
    .ojo { fill: #fff; stroke: #5b4a3a; stroke-width: 1.2; }
    .pupila { fill: #2b2420; }
    .brillo { fill: #fff; }
    .mejilla { fill: #f3b3a6; opacity: 0.7; }
    .chalina { fill: var(--azul); }
    .franja { stroke: var(--dorado); stroke-width: 2.5; }
    g { transition: transform 0.08s linear; }
    .derecha { transform-box: view-box; transform-origin: 80px 32px; }
    :host:hover .derecha { animation: saludar 0.8s ease; }
    @keyframes saludar { 25%, 75% { transform: rotate(14deg); } 50% { transform: rotate(-6deg); } }
    @media (prefers-reduced-motion: reduce) { svg, .derecha { animation: none !important; } }
  `,
})
export class Llama {
  private readonly elemento = inject<ElementRef<HTMLElement>>(ElementRef);
  protected readonly pupilas = signal('');

  protected mirar(e: MouseEvent): void {
    const r = this.elemento.nativeElement.getBoundingClientRect();
    const dx = e.clientX - (r.left + r.width / 2), dy = e.clientY - (r.top + r.height * 0.42);
    const d = Math.max(1, Math.hypot(dx, dy)), m = Math.min(3, d / 50);
    this.pupilas.set(`translate(${((dx / d) * m).toFixed(1)} ${((dy / d) * m).toFixed(1)})`);
  }
}
