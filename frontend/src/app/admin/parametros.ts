import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';

interface Parametro { clave: string; valor: number; descripcion: string; }

/** CU-37: plazos y umbrales del reglamento; un cambio rige desde la siguiente operación. */
@Component({
  selector: 'app-parametros',
  imports: [FormsModule],
  template: `
    <h2 class="titulo-pagina">Parámetros del reglamento</h2>
    <p class="subtitulo-pagina">RCO 001-2020-UNTELS: Art. 18, 21, 29 y 30. Cambia un valor solo si lo aprueba una nueva resolución.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    <div class="tarjeta">
      <table class="tabla">
        <thead><tr><th>Parámetro</th><th>Valor</th><th></th></tr></thead>
        <tbody>
          @for (p of lista(); track p.clave) {
            <tr>
              <td>{{ p.descripcion }}<br /><small>{{ p.clave }}</small></td>
              <td><input type="number" min="1" [(ngModel)]="valores[p.clave]" [attr.aria-label]="p.descripcion" style="width: 7rem" /></td>
              <td><button class="boton boton-chico" type="button" [disabled]="valores[p.clave] === p.valor" (click)="guardar(p)">Guardar</button></td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class Parametros {
  private readonly http = inject(HttpClient);
  protected readonly lista = signal<Parametro[]>([]);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected valores: Record<string, number> = {};

  constructor() {
    this.http.get<Parametro[]>(`${API_URL}/practicas/admin/parametros`).subscribe((l) => this.poner(l));
  }

  protected guardar(p: Parametro): void {
    this.mensaje.set(''); this.error.set('');
    this.http.put<Parametro[]>(`${API_URL}/practicas/admin/parametros/${p.clave}`, { valor: this.valores[p.clave] }).subscribe({
      next: (l) => { this.poner(l); this.mensaje.set(`${p.descripcion}: ahora ${this.valores[p.clave]}.`); },
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'No se pudo guardar.'),
    });
  }

  private poner(l: Parametro[]): void {
    this.lista.set(l);
    this.valores = Object.fromEntries(l.map((p) => [p.clave, p.valor]));
  }
}
