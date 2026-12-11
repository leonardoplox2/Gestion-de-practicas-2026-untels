import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { API_URL } from '../config';
import { Buscador, Paginado, Paginas } from '../tabla-paginada';
import { NOMBRE_ESTADO, claseEstado, descargar } from '../practica';
import { VistaPlaza } from '../plaza';

/** CU-12 (entidad receptora): practicantes de la entidad y registro de la carta de aceptación. */
@Component({
  selector: 'app-practicantes',
  imports: [Buscador, Paginas, DatePipe, FormsModule],
  template: `
    <h2 class="titulo-pagina">Practicantes de mi entidad</h2>
    <p class="subtitulo-pagina">Registra la carta de aceptación, reporta incidencias y emite el certificado F-05 al completar las horas.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (lista().length) {
      <div class="tarjeta">
        <app-buscador [tabla]="tabla" pista="Estudiante, código o área" />
        <table class="tabla">
          <thead><tr><th>Estudiante</th><th>Área</th><th>Periodo</th><th>Horas</th><th>Estado</th><th>Acción</th></tr></thead>
          <tbody>
            @for (v of tabla.visibles(); track v.practica.id) {
              <tr>
                <td>{{ v.practica.estudianteNombre }}<br /><small>{{ v.practica.codigoEstudiante }}</small></td>
                <td>{{ v.plaza!.area }}</td>
                <td>{{ v.plaza!.fechaInicio | date: 'dd/MM/yy' }} – {{ v.plaza!.fechaFin | date: 'dd/MM/yy' }}</td>
                <td>{{ v.practica.horas }} h</td>
                <td><span [class]="'estado ' + clase(v.practica.estado)">{{ nombre[v.practica.estado] }}</span></td>
                <td>
                  @if (v.practica.estado === 'EN_CURSO') {
                    <div class="acciones">
                      <select [(ngModel)]="desempeno[v.practica.id]" aria-label="Desempeño">
                        <option value="">Desempeño…</option><option>Excelente</option><option>Muy bueno</option><option>Bueno</option><option>Regular</option>
                      </select>
                      <button class="boton boton-chico" type="button" (click)="certificar(v)">Emitir certificado F-05</button>
                    </div>
                    <div class="acciones seccion-chica">
                      <select [(ngModel)]="tipo[v.practica.id]" aria-label="Tipo de reporte"><option value="INCIDENCIA">Incidencia</option><option value="ABANDONO">Abandono</option></select>
                      <input [(ngModel)]="descripcion[v.practica.id]" placeholder="Describe lo ocurrido" />
                      <button class="boton boton-chico boton-secundario" type="button" (click)="reportar(v)">Reportar</button>
                    </div>
                  } @else if (v.practica.estado === 'CONCLUIDA' || v.practica.estado === 'CON_CONSTANCIA') {
                    <button class="boton boton-chico boton-secundario" type="button" (click)="pdf(v)">Certificado PDF</button>
                  } @else if (v.practica.estado === 'EN_POSTULACION' && v.plaza!.entidadApta && v.plaza!.fechaCompromiso) {
                    <div class="acciones">
                      <input [(ngModel)]="numero[v.practica.id]" placeholder="N.° de carta" />
                      <input type="date" [(ngModel)]="fecha[v.practica.id]" aria-label="Fecha de la carta" />
                      <button class="boton boton-chico" type="button" (click)="aceptar(v)">Registrar</button>
                    </div>
                  } @else if (v.plaza!.numeroDocumento) {
                    <small>N.° {{ v.plaza!.numeroDocumento }}</small>
                  } @else {
                    <small>Esperando verificación y compromiso</small>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
        <app-paginas [tabla]="tabla" />
      </div>
    } @else {
      <p class="aviso">Tu entidad aún no tiene practicantes registrados.</p>
    }
  `,
  styles: `.acciones input, .acciones select { max-width: 160px; } .seccion-chica { margin-top: 0.4rem; }`,
})
export class Practicantes {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly lista = signal<VistaPlaza[]>([]);
  protected readonly tabla = new Paginado(() => this.lista());
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected numero: Record<number, string> = {};
  protected fecha: Record<number, string> = {};

  protected desempeno: Record<number, string> = {};
  protected tipo: Record<number, string> = {};
  protected descripcion: Record<number, string> = {};

  constructor() {
    this.cargar();
  }

  protected certificar(v: VistaPlaza): void {
    this.enviar(`${v.practica.id}/certificado`, { desempeno: this.desempeno[v.practica.id] ?? '' },
      `Certificado F-05 emitido; la práctica de ${v.practica.estudianteNombre} concluyó.`);
  }

  protected reportar(v: VistaPlaza): void {
    this.enviar(`${v.practica.id}/incidencias`, { tipo: this.tipo[v.practica.id] ?? 'INCIDENCIA', descripcion: this.descripcion[v.practica.id] ?? '' },
      'Reporte enviado al Director de Escuela.');
  }

  protected pdf(v: VistaPlaza): void {
    this.http.get(`${API_URL}/practicas/entidad/practicantes/${v.practica.id}/certificado`, { responseType: 'blob' })
      .subscribe((p) => descargar(p, `certificado-${v.practica.codigoEstudiante}.pdf`));
  }

  private enviar(ruta: string, cuerpo: object, ok: string): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/entidad/practicantes/${ruta}`, cuerpo).subscribe({
      next: () => { this.mensaje.set(ok); this.cargar(); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo completar la acción.'),
    });
  }

  protected aceptar(v: VistaPlaza): void {
    this.error.set('');
    this.http.post(`${API_URL}/practicas/entidad/practicantes/${v.practica.id}/aceptacion`,
      { numero: this.numero[v.practica.id] ?? '', fecha: this.fecha[v.practica.id] || null }).subscribe({
      next: () => { this.mensaje.set(`Carta de aceptación registrada para ${v.practica.estudianteNombre}.`); this.cargar(); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo registrar.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaPlaza[]>(`${API_URL}/practicas/entidad/practicantes`).subscribe({
      next: (l) => {
        // Valores iniciales visibles en los desplegables de cada fila.
        l.forEach((v) => { this.desempeno[v.practica.id] ??= ''; this.tipo[v.practica.id] ??= 'INCIDENCIA'; });
        this.lista.set(l);
      },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo cargar la lista.'),
    });
  }
}
