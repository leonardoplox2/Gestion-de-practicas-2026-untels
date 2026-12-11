import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { ResumenExpediente } from '../expediente';

/** Bandeja del docente revisor: expedientes asignados en revisión. */
@Component({
  selector: 'app-bandeja-docente',
  imports: [Buscador, Paginas, DatePipe, RouterLink],
  template: `
    <h2 class="titulo-pagina">Informes por revisar</h2>
    <p class="subtitulo-pagina">Informes finales que el Presidente de la Comisión te asignó.</p>

    @if (expedientes(); as lista) {
      @if (lista.length) {
        <div class="tarjeta">
          <app-buscador [tabla]="tabla" pista="N.°, estudiante, código o entidad" />
          <table class="tabla">
            <thead><tr><th>N.°</th><th>Estudiante</th><th>Entidad</th><th>Presentado</th><th></th></tr></thead>
            <tbody>
              @for (e of tabla.visibles(); track e.id) {
                <tr>
                  <td>{{ e.id }}</td>
                  <td>{{ e.estudianteNombre }}<br /><small>{{ e.codigoEstudiante }}</small></td>
                  <td>{{ e.entidad }}</td>
                  <td>{{ e.fechaPresentacion | date: 'dd/MM/yyyy' }}</td>
                  <td><a class="boton" [routerLink]="['/docente/expediente', e.id]">Revisar</a></td>
                </tr>
              }
            </tbody>
          </table>
          <app-paginas [tabla]="tabla" />
        </div>
      } @else {
        <p class="aviso">No tienes informes asignados.</p>
      }
    } @else {
      <p class="aviso">No se pudo cargar la bandeja.</p>
    }
  `,
  styles: `small { color: var(--texto-suave); } .boton { padding: 0.45rem 0.9rem; }`,
})
export class BandejaDocente {
  protected readonly expedientes = toSignal(
    inject(HttpClient)
      .get<ResumenExpediente[]>(`${API_URL}/practicas/docente/expedientes`)
      .pipe(catchError(() => of(null))),
  );
  protected readonly tabla = new Paginado(() => this.expedientes() ?? []);
}
