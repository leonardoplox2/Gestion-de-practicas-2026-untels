import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';

interface AccesoDenegado { fecha: string; usuario: string; roles: string; metodo: string; recurso: string; motivo: string; }

/** Seguridad (Avance 3, Tabla 4): últimos accesos denegados que registró el sistema. */
@Component({
  selector: 'app-auditoria',
  imports: [Buscador, Paginas, DatePipe],
  template: `
    <h2 class="titulo-pagina">Auditoría de accesos</h2>
    <p class="subtitulo-pagina">Cada intento de ver u operar algo sin permiso se rechaza (403) y queda registrado aquí.</p>
    <div class="tarjeta">
      <app-buscador [tabla]="tabla" pista="Usuario, ruta o motivo" />
      <table class="tabla">
        <thead><tr><th>Fecha</th><th>Usuario</th><th>Petición</th><th>Motivo</th></tr></thead>
        <tbody>
          @for (a of tabla.visibles(); track $index) {
            <tr>
              <td>{{ a.fecha | date: 'dd/MM/yyyy HH:mm:ss' }}</td>
              <td>{{ a.usuario }}<br /><small>{{ a.roles }}</small></td>
              <td><code>{{ a.metodo }} {{ a.recurso }}</code></td>
              <td><small>{{ a.motivo }}</small></td>
            </tr>
          } @empty {
            <tr><td colspan="4"><small>No hay accesos denegados.</small></td></tr>
          }
        </tbody>
      </table>
      <app-paginas [tabla]="tabla" />
    </div>
  `,
  styles: `code { font-size: 0.8rem; word-break: break-all; }`,
})
export class Auditoria {
  protected readonly lista = signal<AccesoDenegado[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());

  constructor() {
    inject(HttpClient).get<AccesoDenegado[]>(`${API_URL}/practicas/admin/auditoria`).subscribe((l) => this.lista.set(l));
  }
}
