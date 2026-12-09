import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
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

/** CU-23: el estudiante ve su práctica (GET /api/practicas/yo a través del gateway). */
@Component({
  selector: 'app-mi-practica',
  imports: [DatePipe],
  template: `
    <h2>Mi práctica</h2>
    @if (practica(); as p) {
      <dl class="ficha">
        <dt>Estudiante</dt><dd>{{ p.estudianteNombre }} ({{ p.codigoEstudiante }})</dd>
        <dt>Entidad</dt><dd>{{ p.entidad }}</dd>
        <dt>Periodo</dt><dd>{{ p.fechaInicio | date: 'dd/MM/yyyy' }} – {{ p.fechaFin | date: 'dd/MM/yyyy' }}</dd>
        <dt>Horas</dt><dd>{{ p.horas }}</dd>
        <dt>Estado</dt><dd><span class="estado">{{ p.estado }}</span></dd>
      </dl>
    } @else {
      <p class="vacio">No se encontró una práctica registrada o el servidor no responde.</p>
    }
  `,
})
export class MiPractica {
  protected readonly practica = toSignal(
    inject(HttpClient)
      .get<Practica>(`${API_URL}/practicas/yo`)
      .pipe(catchError(() => of(null))),
  );
}
