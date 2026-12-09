import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { API_URL } from '../config';

interface Practica {
  estudianteNombre: string;
  codigoEstudiante: string;
  entidad: string;
  fechaInicio: string;
  fechaFin: string;
  horas: number;
  estado: string;
}

/** Etapas del informe final según el flujo propuesto (CU-39 a CU-43). */
const ETAPAS = ['Presentado', 'Docente asignado', 'Preevaluación IA', 'Revisión docente', 'Aprobado', 'Entregado'];

/** CU-23: el estudiante ve su práctica (GET /api/practicas/yo a través del gateway). */
@Component({
  selector: 'app-mi-practica',
  imports: [DatePipe, RouterLink],
  template: `
    <h2 class="titulo-pagina">Mi práctica</h2>
    <p class="subtitulo-pagina">Datos registrados de tu práctica preprofesional.</p>

    @if (practica(); as p) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera">
          <h3>{{ p.entidad }}</h3>
          <span class="estado" [class.estado-exito]="p.estado === 'CONCLUIDA'" [class.estado-pendiente]="p.estado !== 'CONCLUIDA'">
            {{ p.estado === 'CONCLUIDA' ? 'Concluida' : 'En curso' }}
          </span>
        </header>
        <div class="tarjeta-cuerpo">
          <dl class="ficha">
            <div><dt>Estudiante</dt><dd>{{ p.estudianteNombre }}</dd></div>
            <div><dt>Código</dt><dd>{{ p.codigoEstudiante }}</dd></div>
            <div><dt>Periodo</dt><dd>{{ p.fechaInicio | date: 'dd/MM/yyyy' }} – {{ p.fechaFin | date: 'dd/MM/yyyy' }}</dd></div>
            <div><dt>Horas acumuladas</dt><dd>{{ p.horas }} h</dd></div>
          </dl>
        </div>
      </article>

      <article class="tarjeta seguimiento">
        <header class="tarjeta-cabecera"><h3>Informe final</h3></header>
        <div class="tarjeta-cuerpo">
          <ol class="etapas">
            @for (etapa of etapas; track etapa) {
              <li>{{ etapa }}</li>
            }
          </ol>
          @if (p.estado === 'CONCLUIDA') {
            <p>Tu práctica está concluida. El siguiente paso es presentar tu informe final con la declaración jurada.</p>
            <a class="boton" routerLink="/informe">Presentar informe final</a>
          }
        </div>
      </article>
    } @else {
      <p class="aviso">No se encontró una práctica registrada o el servidor no responde.</p>
    }
  `,
  styles: `
    .seguimiento { margin-top: 1.5rem; }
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
    .etapas li + li::after {
      content: ''; position: absolute; top: 1rem; left: -50%; width: 100%; height: 2px; background: var(--borde);
    }
  `,
})
export class MiPractica {
  protected readonly etapas = ETAPAS;
  protected readonly practica = toSignal(
    inject(HttpClient)
      .get<Practica>(`${API_URL}/practicas/yo`)
      .pipe(catchError(() => of(null))),
  );
}
