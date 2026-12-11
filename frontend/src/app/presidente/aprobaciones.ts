import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { ResumenExpediente } from '../expediente';

/** CU-43: el Presidente de la Comisión aprueba el memorándum o lo devuelve al docente con un motivo. */
@Component({
  selector: 'app-aprobaciones',
  imports: [Buscador, Paginas, FormsModule],
  template: `
    <h2 class="titulo-pagina">Memorándums por aprobar</h2>
    <p class="subtitulo-pagina">Los docentes revisores te enviaron estos memorándums. Revísalos y apruébalos o devuélvelos.</p>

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
                    <button class="boton" type="button" (click)="aprobar(e)">Aprobar</button>
                    <button class="boton boton-secundario" type="button" (click)="devolviendo.set(e.id); comentario = ''">Devolver</button>
                  </td>
                </tr>
                @if (devolviendo() === e.id) {
                  <tr class="devolucion">
                    <td></td>
                    <td colspan="4">
                      <form (submit)="$event.preventDefault(); devolver(e)">
                        <textarea name="comentario" [(ngModel)]="comentario" rows="2" required
                          placeholder="Motivo de la devolución para el docente"></textarea>
                        <div>
                          <button class="boton" type="submit">Devolver al docente</button>
                          <button class="boton boton-secundario" type="button" (click)="devolviendo.set(null)">Cancelar</button>
                        </div>
                      </form>
                    </td>
                  </tr>
                }
              }
            </tbody>
          </table>
          <app-paginas [tabla]="tabla" />
        </div>
      } @else {
        <p class="aviso">No hay memorándums por aprobar.</p>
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
    .devolucion td { background: #f6fafd; }
    .devolucion form { display: flex; gap: 0.75rem; align-items: flex-start; }
    .devolucion textarea { flex: 1; font: inherit; padding: 0.5rem 0.6rem; border: 1px solid var(--borde); border-radius: 8px; }
    .devolucion form div { display: flex; gap: 0.5rem; }
    .confirmacion { background: #e2f3e8; color: var(--exito); padding: 0.75rem 1rem; border-radius: 8px; }
  `,
})
export class Aprobaciones {
  private readonly http = inject(HttpClient);

  protected readonly expedientes = signal<ResumenExpediente[] | null>(null);
  protected readonly tabla = new Paginado(() => this.expedientes() ?? []);
  protected readonly devolviendo = signal<number | null>(null);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected comentario = '';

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

  protected aprobar(e: ResumenExpediente): void {
    this.decidir(e, 'aprobacion', {}, `Memorándum del expediente N.° ${e.id} aprobado. Pasa a Secretaría para la entrega.`);
  }

  protected devolver(e: ResumenExpediente): void {
    this.decidir(e, 'devolucion', { comentario: this.comentario }, `Expediente N.° ${e.id} devuelto al docente revisor.`);
  }

  private decidir(e: ResumenExpediente, accion: string, cuerpo: object, exito: string): void {
    this.http.post(`${API_URL}/practicas/expedientes/${e.id}/${accion}`, cuerpo).subscribe({
      next: () => {
        this.mensaje.set(exito);
        this.devolviendo.set(null);
        this.cargar();
      },
      error: (r: HttpErrorResponse) => this.mensaje.set(r.error?.detail ?? 'No se pudo guardar la decisión.'),
    });
  }

  private cargar(): void {
    this.http
      .get<ResumenExpediente[]>(`${API_URL}/practicas/expedientes`, { params: { estado: 'EN_APROBACION' } })
      .subscribe({
        next: (l) => this.expedientes.set(l),
        error: () => this.error.set('No se pudo cargar la bandeja.'),
      });
  }
}
