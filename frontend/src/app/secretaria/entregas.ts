import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { ResumenExpediente } from '../expediente';

/** CU-43: Secretaría entrega al estudiante los memorándums que aprobó el Presidente. */
@Component({
  selector: 'app-entregas',
  imports: [Buscador, Paginas],
  template: `
    <h2 class="titulo-pagina">Memorándums por entregar</h2>
    <p class="subtitulo-pagina">Memorándums aprobados por el Presidente de la Comisión. Al marcarlos como entregados, el estudiante puede descargarlos.</p>

    @if (mensaje()) {
      <p class="confirmacion" role="status">{{ mensaje() }}</p>
    }

    @if (expedientes(); as lista) {
      @if (lista.length) {
        <div class="tarjeta">
          <app-buscador [tabla]="tabla" pista="N.°, estudiante, docente o entidad" />
          <table class="tabla">
            <thead>
              <tr><th>N.°</th><th>Estudiante</th><th>Docente revisor</th><th>Resultado</th><th></th></tr>
            </thead>
            <tbody>
              @for (e of tabla.visibles(); track e.id) {
                <tr>
                  <td>{{ e.id }}</td>
                  <td>{{ e.estudianteNombre }}<br /><small>{{ e.codigoEstudiante }} · {{ e.entidad }}</small></td>
                  <td>{{ e.docenteNombre }}</td>
                  <td>
                    <span class="estado" [class.estado-exito]="e.resultado === 'CONFORME'" [class.estado-pendiente]="e.resultado === 'OBSERVADO'">
                      {{ e.resultado === 'CONFORME' ? 'Conforme' : 'Observado' }}
                    </span>
                  </td>
                  <td class="acciones">
                    <button class="boton boton-secundario" type="button" (click)="verMemorandum(e)">Ver memorándum</button>
                    <button class="boton" type="button" (click)="entregar(e)">Marcar como entregado</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
          <app-paginas [tabla]="tabla" />
        </div>
      } @else {
        <p class="aviso">No hay memorándums por entregar.</p>
      }
    } @else if (error()) {
      <p class="aviso">{{ error() }}</p>
    }
  `,
  styles: `
    small { color: var(--texto-suave); }
    .acciones { display: flex; gap: 0.5rem; justify-content: flex-end; }
    .acciones .boton { padding: 0.45rem 0.9rem; white-space: nowrap; }
    .boton-secundario { background: #fff; color: var(--azul); border: 1px solid var(--azul); }
    .confirmacion { background: #e2f3e8; color: var(--exito); padding: 0.75rem 1rem; border-radius: 8px; }
  `,
})
export class Entregas {
  private readonly http = inject(HttpClient);

  protected readonly expedientes = signal<ResumenExpediente[] | null>(null);
  protected readonly tabla = new Paginado(() => this.expedientes() ?? []);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');

  constructor() {
    this.cargar();
  }

  protected verMemorandum(e: ResumenExpediente): void {
    this.http
      .get(`${API_URL}/practicas/expedientes/${e.id}/memorandum`, { responseType: 'blob' })
      .subscribe({
        next: (pdf) => window.open(URL.createObjectURL(pdf), '_blank'),
        error: () => this.mensaje.set('No se pudo generar el memorándum. ¿Está corriendo el servicio documentos?'),
      });
  }

  protected entregar(e: ResumenExpediente): void {
    this.http.post(`${API_URL}/practicas/expedientes/${e.id}/entrega`, {}).subscribe({
      next: () => {
        this.mensaje.set(`Memorándum del expediente N.° ${e.id} entregado a ${e.estudianteNombre}.`);
        this.cargar();
      },
      error: (r: HttpErrorResponse) => this.mensaje.set(r.error?.detail ?? 'No se pudo registrar la entrega.'),
    });
  }

  private cargar(): void {
    this.http
      .get<ResumenExpediente[]>(`${API_URL}/practicas/expedientes`, { params: { estado: 'APROBADO' } })
      .subscribe({
        next: (l) => this.expedientes.set(l),
        error: () => this.error.set('No se pudo cargar la bandeja.'),
      });
  }
}
