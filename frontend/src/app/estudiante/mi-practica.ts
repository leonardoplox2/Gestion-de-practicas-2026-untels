import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { API_URL } from '../config';
import { EstadoExpediente, Expediente } from '../expediente';
import { NOMBRE_ESTADO, Practica, claseEstado, descargar } from '../practica';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { VistaCierre } from '../comision/cierres';


/** Etapas del informe final según el flujo propuesto (CU-39 a CU-43). */
/** Cuántas etapas están cumplidas según el estado del expediente. */
const ETAPAS_CUMPLIDAS: Record<EstadoExpediente, number> = { POR_ASIGNAR: 1, EN_REVISION: 2, EN_APROBACION: 4, APROBADO: 5, ENTREGADO: 6 };

const ETAPAS = ['Presentado', 'Docente asignado', 'Preevaluación IA', 'Revisión docente', 'Aprobado', 'Entregado'];

/** CU-23: el estudiante ve su práctica (GET /api/practicas/yo a través del gateway). */
@Component({
  selector: 'app-mi-practica',
  imports: [DatePipe, RouterLink, FormsModule],
  template: `
    <h2 class="titulo-pagina">Mi práctica</h2>
    <p class="subtitulo-pagina">Datos registrados de tu práctica preprofesional.</p>

    @if (practica(); as p) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera">
          <h3>{{ p.entidad ?? 'Entidad por definir' }}</h3>
          <span [class]="'estado ' + clase(p.estado)">{{ nombre[p.estado] }}</span>
        </header>
        <div class="tarjeta-cuerpo">
          <dl class="ficha">
            <div><dt>Estudiante</dt><dd>{{ p.estudianteNombre }}</dd></div>
            <div><dt>Código</dt><dd>{{ p.codigoEstudiante }}</dd></div>
            <div><dt>Periodo</dt><dd>
              @if (p.fechaInicio) { {{ p.fechaInicio | date: 'dd/MM/yyyy' }} – {{ p.fechaFin | date: 'dd/MM/yyyy' }} } @else { Por definir }
            </dd></div>
            <div><dt>Horas acumuladas</dt><dd>{{ p.horas }} h</dd></div>
          </dl>
        </div>
      </article>

      @if (expediente() || p.estado === 'CONCLUIDA' || p.estado === 'CON_CONSTANCIA') {
      <article class="tarjeta seguimiento">
        <header class="tarjeta-cabecera"><h3>Informe final</h3></header>
        <div class="tarjeta-cuerpo">
          <ol class="etapas">
            @for (etapa of etapas; track etapa; let i = $index) {
              <li [class.cumplida]="i < cumplidas()">{{ etapa }}</li>
            }
          </ol>
          @if (expediente(); as e) {
            @if (e.estado === 'ENTREGADO') {
              <div class="resultado">
                <p>
                  Resultado de la revisión:
                  <span class="estado" [class.estado-exito]="e.resultado === 'CONFORME'" [class.estado-pendiente]="e.resultado === 'OBSERVADO'">
                    {{ e.resultado === 'CONFORME' ? 'Conforme' : 'Observado' }}
                  </span>
                  · entregado el {{ e.fechaEntrega | date: 'dd/MM/yyyy' }}
                </p>
                <button class="boton" type="button" (click)="descargarMemorandum()">Descargar memorándum (PDF)</button>
              </div>
              @if (e.resultado === 'OBSERVADO') {
                <p>Corrige tu informe según las observaciones del memorándum y vuelve a presentarlo.</p>
                <a class="boton" routerLink="/informe">Presentar informe corregido</a>
              }
            } @else if (e.expedienteAnteriorId) {
              <p>Presentaste tu informe corregido (expediente N.° {{ e.id }}). Lo revisa otra vez el mismo docente.</p>
            } @else {
              <p>Tu informe ya fue presentado. Sigue su avance en esta línea de etapas.</p>
            }
          } @else if (p.estado === 'CONCLUIDA') {
            <p>Tu práctica está concluida. El siguiente paso es presentar tu informe final con la declaración jurada.</p>
            <a class="boton" routerLink="/informe">Presentar informe final</a>
          }
        </div>
      </article>
      }
      @if (cierre(); as c) {
        @if (p.estado === 'CONCLUIDA' && !c.presentoInforme) {
          <article class="tarjeta seguimiento">
            <header class="tarjeta-cabecera"><h3>Plazo del informe final</h3>
              <span class="estado estado-pendiente">Hasta el {{ c.fechaLimite | date: 'dd/MM/yyyy' }}</span></header>
            <div class="tarjeta-cuerpo">
              @if (c.ampliacion) {
                <p>Ampliación (Art. 30): <strong>{{ c.ampliacion.estado === 'PENDIENTE' ? 'en evaluación por el Director' : c.ampliacion.estado === 'APROBADA' ? 'aprobada' : 'rechazada' }}</strong>
                  @if (c.ampliacion.resolucion) { · {{ c.ampliacion.resolucion }} }</p>
              } @else {
                <p>Si no llegas a tiempo, puedes pedir una única ampliación de 30 días antes de que venza el plazo.</p>
                <div class="formulario">
                  <label class="ancho">Motivo <textarea [(ngModel)]="motivo" maxlength="1000"></textarea></label>
                  <div><button class="boton boton-secundario" type="button" (click)="ampliar()">Solicitar ampliación</button></div>
                </div>
              }
              @if (mensaje()) { <p class="alerta seccion">{{ mensaje() }}</p> }
            </div>
          </article>
        }
        @if (p.estado === 'CON_CONSTANCIA') {
          <article class="tarjeta seguimiento">
            <header class="tarjeta-cabecera"><h3>Constancia de prácticas preprofesionales</h3><span class="estado estado-exito">Emitida</span></header>
            <div class="tarjeta-cuerpo acciones entre">
              <span>N.° {{ c.cierre?.numeroConstancia }} · dictamen N.° {{ c.cierre?.numeroDictamen }}</span>
              <button class="boton" type="button" (click)="constancia()">Descargar constancia (PDF)</button>
            </div>
          </article>
        } @else if (c.cierre) {
          <p class="aviso seccion">La Comisión emitió el dictamen N.° {{ c.cierre.numeroDictamen }}. El Director emitirá tu constancia.</p>
        }
        @if (p.estado === 'SIN_VALIDEZ') {
          <p class="alerta seccion">Tu práctica quedó sin validez porque venció el plazo del informe final (Art. 30). Comunícate con tu Escuela.</p>
        }
        @if (p.estado === 'ANULADA') {
          <p class="alerta seccion">Tu práctica fue anulada por sanción. Revisa tus notificaciones.</p>
        }
      }
      @if (p.estado === 'SOLICITADA' || p.estado === 'SOLICITUD_OBSERVADA' || p.estado === 'CARTA_EMITIDA') {
        <p class="aviso seccion">Sigue tu solicitud en <a routerLink="/solicitud">Carta de presentación</a>.</p>
      }
    } @else {
      <p class="aviso">Aún no tienes una práctica registrada. Empieza en <a routerLink="/solicitud">Carta de presentación</a>.</p>
    }
  `,
  styles: `
    .seguimiento { margin-top: 1.5rem; }
    .entre { justify-content: space-between; }
    .resultado { display: flex; justify-content: space-between; align-items: center; gap: 1rem; flex-wrap: wrap; }
    .etapas { display: flex; list-style: none; padding: 0; margin: 0 0 1.25rem; counter-reset: etapa; }
    .etapas li {
      flex: 1; position: relative; text-align: center; font-size: 0.8rem; color: var(--texto-suave);
      counter-increment: etapa; padding-top: 2.4rem;
    }
    .etapas li::before {
      content: counter(etapa); position: absolute; top: 0; left: 50%; transform: translateX(-50%);
      width: 2rem; height: 2rem; border-radius: 50%; display: grid; place-items: center;
      background: #fff; border: 2px solid var(--borde); color: var(--texto-suave); font-weight: 700; z-index: 1;
    }
    .etapas li.cumplida { color: var(--azul-oscuro); font-weight: 600; }
    .etapas li.cumplida::before { background: var(--azul); border-color: var(--azul); color: #fff; }
    .etapas li.cumplida + li.cumplida::after { background: var(--azul); }
    .etapas li + li::after {
      content: ''; position: absolute; top: 1rem; left: -50%; width: 100%; height: 2px; background: var(--borde);
    }
  `,
})
export class MiPractica {
  private readonly http = inject(HttpClient);
  protected readonly etapas = ETAPAS;
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly cierre = signal<VistaCierre | null>(null);
  protected readonly mensaje = signal('');
  protected motivo = '';

  constructor() {
    this.http.get<VistaCierre>(`${API_URL}/practicas/yo/cierre`).subscribe({ next: (c) => this.cierre.set(c), error: () => {} });
  }

  protected ampliar(): void {
    this.http.post<VistaCierre>(`${API_URL}/practicas/yo/ampliacion`, { motivo: this.motivo }).subscribe({
      next: (c) => { this.cierre.set(c); this.mensaje.set(''); },
      error: (r: HttpErrorResponse) => this.mensaje.set(r.error?.detail ?? 'No se pudo solicitar.'),
    });
  }

  protected constancia(): void {
    this.http.get(`${API_URL}/practicas/yo/constancia`, { responseType: 'blob' }).subscribe((pdf) => descargar(pdf, 'constancia-practicas.pdf'));
  }
  protected readonly clase = claseEstado;
  protected readonly expediente = toSignal(
    this.http.get<Expediente>(`${API_URL}/practicas/yo/expediente`).pipe(catchError(() => of(null))),
  );
  protected readonly cumplidas = computed(() => {
    const e = this.expediente();
    return e ? ETAPAS_CUMPLIDAS[e.estado] : 0;
  });
  protected descargarMemorandum(): void {
    this.http.get(`${API_URL}/practicas/yo/expediente/memorandum`, { responseType: 'blob' })
      .subscribe((pdf) => descargar(pdf, 'memorandum-informe-final.pdf'));
  }

  protected readonly practica = toSignal(
    this.http
      .get<Practica>(`${API_URL}/practicas/yo`)
      .pipe(catchError(() => of(null))),
  );
}
