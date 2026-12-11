import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';

interface Caso {
  id: number; practicaId: number | null; descripcion: string; registradoPor: string; fecha: string;
  estado: 'PENDIENTE' | 'RESUELTO'; resolucion: string | null; resueltoPor: string | null; fechaResolucion: string | null;
}
interface VistaCaso { caso: Caso; estudiante: string | null; }

/** CU-38: casos que el reglamento no contempla (2.ª disposición complementaria final). */
interface OpcionPractica { id: number; estudiante: string; codigo: string; estado: string; }

@Component({
  selector: 'app-casos',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Casos no contemplados</h2>
    <p class="subtitulo-pagina">Lo no previsto en el reglamento lo resuelve la Dirección de Escuela o el Coordinador académico.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <section class="tarjeta">
      <header class="tarjeta-cabecera"><h3>Registrar un caso</h3></header>
      <form class="tarjeta-cuerpo formulario" (ngSubmit)="registrar()">
        <label>Práctica relacionada (opcional)
          <select name="practica" [(ngModel)]="practicaId">
            <option [ngValue]="null">— Caso general, sin práctica —</option>
            @for (o of practicas(); track o.id) { <option [ngValue]="o.id">{{ o.estudiante }} · {{ o.codigo }} (N.° {{ o.id }})</option> }
          </select>
        </label>
        <label class="ancho">Descripción<textarea name="descripcion" [(ngModel)]="descripcion" rows="3" maxlength="1000"></textarea></label>
        <div class="acciones"><button class="boton" type="submit">Registrar</button></div>
      </form>
    </section>

    <div class="tarjeta seccion">
      <app-buscador [tabla]="tabla" pista="Estudiante, código o descripción" />
      <table class="tabla">
        <thead><tr><th>N.°</th><th>Caso</th><th>Registrado</th><th>Resolución</th></tr></thead>
        <tbody>
          @for (v of tabla.visibles(); track v.caso.id) {
            <tr>
              <td>{{ v.caso.id }}</td>
              <td>{{ v.caso.descripcion }}@if (v.estudiante) { <br /><small>Práctica {{ v.caso.practicaId }} · {{ v.estudiante }}</small> }</td>
              <td>{{ v.caso.fecha | date: 'dd/MM/yyyy' }}<br /><small>{{ v.caso.registradoPor }}</small></td>
              <td>
                @if (v.caso.estado === 'PENDIENTE') {
                  <div class="acciones">
                    <input [(ngModel)]="texto[v.caso.id]" placeholder="Resolución" />
                    <button class="boton boton-chico" type="button" (click)="resolver(v)">Resolver</button>
                  </div>
                } @else {
                  <span class="estado estado-exito">Resuelto</span> {{ v.caso.resolucion }}
                  <br /><small>{{ v.caso.resueltoPor }} · {{ v.caso.fechaResolucion | date: 'dd/MM/yyyy' }}</small>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="4"><small>No hay casos registrados.</small></td></tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
  styles: `.acciones input { min-width: 220px; } textarea { width: 100%; }`,
})
export class Casos {
  private readonly http = inject(HttpClient);
  protected readonly lista = signal<VistaCaso[]>([]);
  protected readonly practicas = signal<OpcionPractica[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected practicaId: number | null = null;
  protected descripcion = '';
  protected texto: Record<number, string> = {};

  constructor() {
    this.cargar();
  }

  protected registrar(): void {
    this.limpiar();
    this.http.post<VistaCaso>(`${API_URL}/practicas/casos`, { practicaId: this.practicaId || null, descripcion: this.descripcion }).subscribe({
      next: (v) => { this.mensaje.set(`Caso N.° ${v.caso.id} registrado; se avisó al Coordinador.`); this.descripcion = ''; this.practicaId = null; this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo registrar.'),
    });
  }

  protected resolver(v: VistaCaso): void {
    this.limpiar();
    this.http.post(`${API_URL}/practicas/casos/${v.caso.id}/resolucion`, { resolucion: this.texto[v.caso.id] ?? '' }).subscribe({
      next: () => { this.mensaje.set(`Caso N.° ${v.caso.id} resuelto.`); this.cargar(); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo resolver.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaCaso[]>(`${API_URL}/practicas/casos`).subscribe((l) => this.lista.set(l));
    this.http.get<OpcionPractica[]>(`${API_URL}/practicas/casos/practicas`).subscribe((l) => this.practicas.set(l));
  }

  private limpiar(): void { this.mensaje.set(''); this.error.set(''); }
}
