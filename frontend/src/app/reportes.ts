import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from './config';
import { NOMBRE_ESTADO, descargar } from './practica';

interface Conteo { clave: string; cantidad: number; }
interface PorEntidad { entidad: string; practicantes: number; horas: number; }
interface Reporte {
  desde: string; hasta: string; practicas: number; horas: number; porEstado: Conteo[]; porEntidad: PorEntidad[];
  informes: Conteo[]; solicitudes: Conteo[]; incidencias: Conteo[];
}

const ETIQUETA: Record<string, string> = {
  ...NOMBRE_ESTADO, CONFORME: 'Conforme', OBSERVADO: 'Observado', PENDIENTE: 'Pendiente', OBSERVADA: 'Observada',
};

/** CU-35: reporte de prácticas por periodo, con exportación a CSV (Art. 12 y 13). */
@Component({
  selector: 'app-reportes',
  imports: [FormsModule, DecimalPipe],
  template: `
    <h2 class="titulo-pagina">Reportes</h2>
    <p class="subtitulo-pagina">Prácticas que iniciaron (o se solicitaron) en el periodo, horas, informes e incidencias.</p>

    <form class="tarjeta tarjeta-cuerpo formulario" (ngSubmit)="generar()">
      <label>Desde<input type="date" name="desde" [(ngModel)]="desde" required /></label>
      <label>Hasta<input type="date" name="hasta" [(ngModel)]="hasta" required /></label>
      <div class="acciones">
        <button class="boton" type="submit">Generar</button>
        @if (reporte()) { <button class="boton boton-secundario" type="button" (click)="exportar()">Exportar CSV</button> }
      </div>
    </form>
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (reporte(); as r) {
      <div class="cifras seccion">
        <div class="tarjeta cifra"><strong>{{ r.practicas }}</strong><span>prácticas</span></div>
        <div class="tarjeta cifra"><strong>{{ r.horas | number }}</strong><span>horas registradas</span></div>
        <div class="tarjeta cifra"><strong>{{ r.porEntidad.length }}</strong><span>entidades</span></div>
        <div class="tarjeta cifra"><strong>{{ total(r.informes) }}</strong><span>informes presentados</span></div>
      </div>
      <div class="rejilla">
        <section class="tarjeta tarjeta-cuerpo">
          <h3>Prácticas por estado</h3>
          @for (c of r.porEstado; track c.clave) {
            <div class="barra-dato"><span>{{ etiqueta(c.clave) }}</span><span class="pista"><span [style.width.%]="pct(c.cantidad, r.practicas)"></span></span><b>{{ c.cantidad }}</b></div>
          } @empty { <small>Sin datos.</small> }
        </section>
        <section class="tarjeta tarjeta-cuerpo">
          <h3>Informes finales</h3>
          @for (c of r.informes; track c.clave) {
            <div class="barra-dato"><span>{{ etiqueta(c.clave) }}</span><span class="pista"><span [style.width.%]="pct(c.cantidad, total(r.informes))"></span></span><b>{{ c.cantidad }}</b></div>
          } @empty { <small>Sin informes en el periodo.</small> }
          <h3>Solicitudes de carta</h3>
          @for (c of r.solicitudes; track c.clave) {
            <div class="barra-dato"><span>{{ etiqueta(c.clave) }}</span><span class="pista"><span [style.width.%]="pct(c.cantidad, total(r.solicitudes))"></span></span><b>{{ c.cantidad }}</b></div>
          } @empty { <small>Sin solicitudes en el periodo.</small> }
          <h3>Incidencias</h3>
          @for (c of r.incidencias; track c.clave) {
            <div class="barra-dato"><span>{{ c.clave.toLowerCase() }}</span><span class="pista"><span [style.width.%]="pct(c.cantidad, total(r.incidencias))"></span></span><b>{{ c.cantidad }}</b></div>
          } @empty { <small>Sin incidencias.</small> }
        </section>
      </div>
      <div class="tarjeta">
        <header class="tarjeta-cabecera"><h3>Por entidad receptora</h3></header>
        <table class="tabla">
          <thead><tr><th>Entidad</th><th>Practicantes</th><th>Horas</th></tr></thead>
          <tbody>
            @for (e of r.porEntidad; track e.entidad) {
              <tr><td>{{ e.entidad }}</td><td>{{ e.practicantes }}</td><td>{{ e.horas | number }}</td></tr>
            } @empty { <tr><td colspan="3"><small>Sin plazas registradas en el periodo.</small></td></tr> }
          </tbody>
        </table>
      </div>
    }
  `,
  styles: `
    .cifras { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 1rem; margin-bottom: 1rem; }
    .cifra { padding: 1.1rem 1.5rem; display: flex; flex-direction: column; gap: 0.25rem; }
    .cifra strong { font-size: 1.8rem; color: var(--azul-oscuro); font-variant-numeric: tabular-nums; }
    .cifra span { color: var(--texto-suave); font-size: 0.85rem; }
    .rejilla { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 1rem; margin-bottom: 1rem; }
    section h3 { font-size: 0.95rem; margin: 0 0 0.6rem; color: var(--azul-oscuro); }
    section h3 ~ h3 { margin-top: 1.1rem; }
    .barra-dato { display: grid; grid-template-columns: 9rem 1fr 2.5rem; align-items: center; gap: 0.5rem; font-size: 0.85rem; margin-bottom: 0.35rem; }
    .barra-dato b { text-align: right; font-variant-numeric: tabular-nums; }
    .pista { height: 10px; background: #eef2f6; border-radius: 5px; overflow: hidden; }
    .pista span { display: block; height: 100%; background: var(--azul); border-radius: 5px; }
  `,
})
export class Reportes {
  private readonly http = inject(HttpClient);
  protected readonly reporte = signal<Reporte | null>(null);
  protected readonly error = signal('');
  protected desde = `${new Date().getFullYear()}-01-01`;
  protected hasta = new Date().toISOString().slice(0, 10);

  constructor() {
    this.generar();
  }

  protected generar(): void {
    this.error.set('');
    this.http.get<Reporte>(`${API_URL}/practicas/reportes`, { params: { desde: this.desde, hasta: this.hasta } }).subscribe({
      next: (r) => this.reporte.set(r),
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo generar el reporte.'),
    });
  }

  protected etiqueta(clave: string): string { return ETIQUETA[clave] ?? clave; }

  protected total(l: Conteo[]): number { return l.reduce((s, c) => s + c.cantidad, 0); }

  protected pct(n: number, total: number): number { return total ? (100 * n) / total : 0; }

  protected exportar(): void {
    const r = this.reporte();
    if (!r) return;
    const filas: (string | number)[][] = [['Reporte de prácticas', r.desde, r.hasta], [], ['Indicador', 'Valor'],
      ['Prácticas', r.practicas], ['Horas registradas', r.horas], [], ['Estado', 'Cantidad'],
      ...r.porEstado.map((c) => [this.etiqueta(c.clave), c.cantidad]), [], ['Entidad', 'Practicantes', 'Horas'],
      ...r.porEntidad.map((e) => [e.entidad, e.practicantes, e.horas]), [], ['Informe', 'Cantidad'],
      ...r.informes.map((c) => [this.etiqueta(c.clave), c.cantidad]), [], ['Incidencia', 'Cantidad'],
      ...r.incidencias.map((c) => [c.clave, c.cantidad])];
    const csv = filas.map((f) => f.map((v) => `"${String(v).replace(/"/g, '""')}"`).join(';')).join('\r\n');
    descargar(new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8' }), `reporte-practicas-${r.desde}-${r.hasta}.csv`);
  }
}
