import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { catchError, of } from 'rxjs';
import { API_URL } from '../config';
import { ResumenExpediente } from '../expediente';

/** CU-39: bandeja del Presidente de la Comisión con los informes derivados. */
@Component({
  selector: 'app-bandeja-presidente',
  imports: [DatePipe],
  template: `
    <h2 class="titulo-pagina">Expedientes por asignar</h2>
    <p class="subtitulo-pagina">Informes finales presentados que esperan un docente revisor.</p>

    @if (expedientes(); as lista) {
      @if (lista.length) {
        <div class="tarjeta">
          <table class="tabla">
            <thead>
              <tr><th>N.°</th><th>Estudiante</th><th>Código</th><th>Entidad</th><th>Presentado</th><th>Plazo</th></tr>
            </thead>
            <tbody>
              @for (e of lista; track e.id) {
                <tr>
                  <td>{{ e.id }}</td>
                  <td>{{ e.estudianteNombre }}</td>
                  <td>{{ e.codigoEstudiante }}</td>
                  <td>{{ e.entidad }}</td>
                  <td>{{ e.fechaPresentacion | date: 'dd/MM/yyyy' }}</td>
                  <td>
                    <span class="estado" [class.estado-exito]="!e.fueraDePlazo" [class.estado-pendiente]="e.fueraDePlazo">
                      {{ e.fueraDePlazo ? 'Fuera de plazo' : 'En plazo' }}
                    </span>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      } @else {
        <p class="aviso">No hay informes por asignar.</p>
      }
    } @else {
      <p class="aviso">No se pudo cargar la bandeja.</p>
    }
  `,
})
export class BandejaPresidente {
  protected readonly expedientes = toSignal(
    inject(HttpClient)
      .get<ResumenExpediente[]>(`${API_URL}/practicas/expedientes`, { params: { estado: 'POR_ASIGNAR' } })
      .pipe(catchError(() => of(null))),
  );
}
