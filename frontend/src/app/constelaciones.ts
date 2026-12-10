import { afterNextRender, Component, DestroyRef, ElementRef, inject, viewChild } from '@angular/core';

/** Fondo animado de estrellas unidas por líneas (el mismo efecto del login). */
@Component({
  selector: 'app-constelaciones',
  template: `<canvas #lienzo aria-hidden="true"></canvas>`,
  styles: `
    :host { position: absolute; inset: 0; pointer-events: none; overflow: hidden; }
    canvas { width: 100%; height: 100%; display: block; animation: aparecer 1.5s ease 0.8s both; }
    @keyframes aparecer { from { opacity: 0; } }
  `,
})
export class Constelaciones {
  private readonly lienzo = viewChild.required<ElementRef<HTMLCanvasElement>>('lienzo');

  constructor() {
    const destruir = inject(DestroyRef);
    afterNextRender(() => {
      const c = this.lienzo().nativeElement;
      const ctx = c.getContext('2d')!;
      const quieto = matchMedia('(prefers-reduced-motion: reduce)').matches;
      const escala = Math.min(devicePixelRatio || 1, 1.5);
      let estrellas: { x: number; y: number; vx: number; vy: number; r: number; dorada: boolean }[] = [];
      let ancho = 0, alto = 0, cuadro = 0;
      const medir = () => {
        ancho = c.clientWidth; alto = c.clientHeight;
        c.width = ancho * escala; c.height = alto * escala;
        ctx.setTransform(escala, 0, 0, escala, 0, 0);
        const n = Math.min(40, Math.round((ancho * alto) / 9000));
        estrellas = Array.from({ length: n }, () => ({
          x: Math.random() * ancho, y: Math.random() * alto, vx: (Math.random() - 0.5) * 0.2,
          vy: (Math.random() - 0.5) * 0.2, r: Math.random() * 1.4 + 0.5, dorada: Math.random() < 0.2,
        }));
      };
      const dibujar = () => {
        ctx.clearRect(0, 0, ancho, alto);
        for (let i = 0; i < estrellas.length; i++) {
          for (let j = i + 1; j < estrellas.length; j++) {
            const a = estrellas[i], b = estrellas[j], d = Math.hypot(a.x - b.x, a.y - b.y);
            if (d < 95) {
              ctx.strokeStyle = `rgba(255,255,255,${(0.22 * (1 - d / 95)).toFixed(3)})`;
              ctx.lineWidth = 0.7; ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke();
            }
          }
        }
        for (const s of estrellas) {
          ctx.fillStyle = s.dorada ? '#f1c75b' : 'rgba(255,255,255,0.75)';
          ctx.beginPath(); ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2); ctx.fill();
          if (quieto) continue;
          s.x += s.vx; s.y += s.vy;
          if (s.x < 0 || s.x > ancho) s.vx *= -1;
          if (s.y < 0 || s.y > alto) s.vy *= -1;
        }
        if (!quieto) cuadro = requestAnimationFrame(dibujar);
      };
      // Al cambiar el tamaño el canvas se borra: si no hay animación, se dibuja una vez más.
      const observador = new ResizeObserver(() => { medir(); if (quieto) dibujar(); });
      observador.observe(c);
      medir(); dibujar();
      destruir.onDestroy(() => { cancelAnimationFrame(cuadro); observador.disconnect(); });
    });
  }
}
