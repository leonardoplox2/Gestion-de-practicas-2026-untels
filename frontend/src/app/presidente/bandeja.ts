import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { ResumenExpediente } from '../expediente';

interface Docente {
  usuario: string;
  nombre: string;
}

/** CU-39 + CU-40: bandeja del Presidente de la Comisión; asigna un docente revisor a cada informe. */
@Component({
  selector: 'app-bandeja-presidente',
  imports: [Buscador, Paginas, DatePipe],
  template: `
    <h2 class="titulo-pagina">Expedientes por asignar</h2>
    <p class="subtitulo-pagina">Informes finales presentados que esperan un docente revisor.</p>

    @if (mensaje()) {
      <p class="confirmacion" role="status">{{ mensaje() }}</p>
    }

    @if (expedientes(); as lista) {
      @if (lista.length) {
        <div class="tarjeta">
          <app-buscador [tabla]="tabla" pista="N.°, estudiante, código o entidad" />
          <table class="tabla">
            <thead>
              <tr><th>N.°</th><th>Estudiante</th><th>Entidad</th><th>Presentado</th><th>Plazo</th><th>Docente revisor</th></tr>
            </thead>
            <tbody>
              @for (e of tabla.visibles(); track e.id) {
                <tr>
                  <td>{{ e.id }}</td>
                  <td>{{ e.estudianteNombre }}<br /><small>{{ e.codigoEstudiante }}</small></td>
                  <td>{{ e.entidad }}</td>
                  <td>{{ e.fechaPresentacion | date: 'dd/MM/yyyy' }}</td>
                  <td>
                    <span class="estado" [class.estado-exito]="!e.fueraDePlazo" [class.estado-pendiente]="e.fueraDePlazo">
                      {{ e.fueraDePlazo ? 'Fuera de plazo' : 'En plazo' }}
                    </span>
                  </td>
                  <td>
                    <div class="asignar">
                      <select (change)="elegir(e.id, $any($event.target).value)" [attr.aria-label]="'Docente para el expediente ' + e.id">
                        <option value="">Elegir docente…</option>
                        @for (d of docentes(); track d.usuario) {
                          <option [value]="d.usuario">{{ d.nombre }}</option>
                        }
                      </select>
                      <button class="boton" type="button" [disabled]="!elegidos()[e.id]" (click)="asignar(e, elegidos()[e.id])">Asignar</button>
                    </div>
                  </td>
                </tr>
              }
            </tbody>
          </table>
          <app-paginas [tabla]="tabla" />
        </div>
      } @else {
        <p class="aviso">No hay informes por asignar.</p>
      }
    } @else if (error()) {
      <p class="aviso">{{ error() }}</p>
    }
  `,
  styles: `
    small { color: var(--texto-suave); }
    .asignar { display: flex; gap: 0.5rem; }
    .asignar select { font: inherit; padding: 0.45rem 0.6rem; border: 1px solid var(--borde); border-radius: 8px; min-width: 170px; }
    .asignar .boton { padding: 0.45rem 0.9rem; }
    .asignar .boton:disabled { opacity: 0.5; cursor: not-allowed; }
    .confirmacion { background: #e2f3e8; color: var(--exito); padding: 0.75rem 1rem; border-radius: 8px; }
  `,
})
export class BandejaPresidente {
  private readonly http = inject(HttpClient);

  protected readonly expedientes = signal<ResumenExpediente[] | null>(null);
  protected readonly tabla = new Paginado(() => this.expedientes() ?? []);
  protected readonly docentes = signal<Docente[]>([]);
  protected readonly elegidos = signal<Record<number, string>>({});
  protected readonly mensaje = signal('');
  protected readonly error = signal('');

  constructor() {
    this.cargar();
    this.http.get<Docente[]>(`${API_URL}/practicas/docentes`).subscribe((d) => this.docentes.set(d));
  }

  protected elegir(expedienteId: number, docenteUsuario: string): void {
    this.elegidos.update((e) => ({ ...e, [expedienteId]: docenteUsuario }));
  }

  protected asignar(expediente: ResumenExpediente, docenteUsuario: string): void {
    this.http
      .post(`${API_URL}/practicas/expedientes/${expediente.id}/asignacion`, { docenteUsuario })
      .subscribe({
        next: () => {
          const nombre = this.docentes().find((d) => d.usuario === docenteUsuario)?.nombre;
          this.mensaje.set(`Expediente N.° ${expediente.id} asignado a ${nombre}.`);
          this.cargar();
        },
        error: (r: HttpErrorResponse) => this.mensaje.set(r.error?.detail ?? 'No se pudo asignar.'),
      });
  }

  private cargar(): void {
    this.http
      .get<ResumenExpediente[]>(`${API_URL}/practicas/expedientes`, { params: { estado: 'POR_ASIGNAR' } })
      .subscribe({
        next: (l) => this.expedientes.set(l),
        error: () => this.error.set('No se pudo cargar la bandeja.'),
      });
  }
}
