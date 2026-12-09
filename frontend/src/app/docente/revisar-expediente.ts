import { Component, computed, inject, input, OnDestroy, OnInit, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { API_URL } from '../config';
import { Observacion, ResumenExpediente } from '../expediente';

/** CU-41 + CU-42: el docente revisa el borrador que preparó la IA. La última palabra es suya. */
@Component({
  selector: 'app-revisar-expediente',
  imports: [DatePipe, RouterLink],
  template: `
    <a routerLink="/docente/bandeja" class="volver">← Informes por revisar</a>

    @if (expediente(); as e) {
      <h2 class="titulo-pagina">Expediente N.° {{ e.id }} · {{ e.estudianteNombre }}</h2>
      <p class="subtitulo-pagina">
        {{ e.entidad }} · código {{ e.codigoEstudiante }} · presentado el {{ e.fechaPresentacion | date: 'dd/MM/yyyy' }}
      </p>
      <button class="boton boton-secundario" type="button" (click)="abrirInforme()">Ver informe final (PDF)</button>
    }

    <article class="tarjeta borrador">
      <header class="tarjeta-cabecera">
        <h3>Borrador del informe de evaluación</h3>
        @if (observaciones().length) {
          <span class="resumen">
            <span class="estado estado-exito">{{ conformes() }} conformes</span>
            <span class="estado estado-pendiente">{{ observadas() }} observadas</span>
          </span>
        }
      </header>

      @if (observaciones().length) {
        <p class="aviso-ia">
          <strong>Propuesto por la IA</strong> ({{ generadoPor() }}) a partir del reglamento y del banco de observaciones.
          Revísalo: tú confirmas, modificas, agregas o eliminas cada observación.
        </p>
        <table class="tabla">
          <thead><tr><th>N.°</th><th>Sección del informe</th><th>Observación</th><th>Estado</th></tr></thead>
          <tbody>
            @for (o of observaciones(); track o.id) {
              <tr>
                <td>{{ o.numero }}</td>
                <td class="seccion">{{ o.seccion }}</td>
                <td>{{ o.texto }}</td>
                <td>
                  <span class="estado" [class.estado-exito]="o.estado === 'CONFORME'" [class.estado-pendiente]="o.estado === 'OBSERVADO'">
                    {{ o.estado === 'CONFORME' ? 'Conforme' : 'Observado' }}
                  </span>
                </td>
              </tr>
            }
          </tbody>
        </table>
      } @else {
        <div class="tarjeta-cuerpo preparando">
          <span class="spinner" aria-hidden="true"></span>
          La IA está revisando el informe contra el banco de observaciones. Esto toma unos segundos…
        </div>
      }
    </article>
  `,
  styles: `
    .volver { display: inline-block; margin-bottom: 1rem; color: var(--azul); text-decoration: none; }
    .boton-secundario { background: #fff; color: var(--azul); border: 1px solid var(--azul); }
    .boton-secundario:hover { background: #eef5fb; }
    .borrador { margin-top: 1.5rem; }
    .resumen { display: flex; gap: 0.5rem; }
    .aviso-ia { margin: 0; padding: 0.9rem 1.5rem; background: #fdf8e8; border-bottom: 1px solid var(--borde); color: #6b5310; font-size: 0.9rem; }
    .seccion { font-weight: 600; color: var(--azul-oscuro); white-space: nowrap; }
    .preparando { display: flex; align-items: center; gap: 0.75rem; color: var(--texto-suave); }
    .spinner { width: 20px; height: 20px; border: 3px solid var(--borde); border-top-color: var(--azul); border-radius: 50%; animation: girar 0.8s linear infinite; }
    @keyframes girar { to { transform: rotate(360deg); } }
  `,
})
export class RevisarExpediente implements OnInit, OnDestroy {
  private readonly http = inject(HttpClient);
  readonly id = input.required<string>();

  protected readonly expediente = signal<ResumenExpediente | null>(null);
  protected readonly observaciones = signal<Observacion[]>([]);
  protected readonly conformes = computed(() => this.observaciones().filter((o) => o.estado === 'CONFORME').length);
  protected readonly observadas = computed(() => this.observaciones().length - this.conformes());
  protected readonly generadoPor = computed(() => this.observaciones()[0]?.generadoPor ?? '');
  private espera?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    this.http.get<ResumenExpediente>(`${API_URL}/practicas/expedientes/${this.id()}`).subscribe((e) => this.expediente.set(e));
    this.cargarBorrador();
    // Mientras la IA trabaja, se consulta cada 3 segundos.
    this.espera = setInterval(() => (this.observaciones().length ? this.ngOnDestroy() : this.cargarBorrador()), 3000);
  }

  ngOnDestroy(): void {
    clearInterval(this.espera);
  }

  protected abrirInforme(): void {
    this.http
      .get(`${API_URL}/practicas/expedientes/${this.id()}/informe`, { responseType: 'blob' })
      .subscribe((pdf) => window.open(URL.createObjectURL(pdf), '_blank'));
  }

  private cargarBorrador(): void {
    this.http
      .get<Observacion[]>(`${API_URL}/practicas/expedientes/${this.id()}/observaciones`)
      .subscribe((o) => this.observaciones.set(o));
  }
}
