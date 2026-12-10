import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { NOMBRE_ESTADO, Practica, claseEstado, descargar } from '../practica';

export interface Solicitud {
  practicaId: number;
  ciclosAprobados: number;
  creditos: number;
  fechaSolicitud: string;
  observacion: string | null;
  numeroCarta: string | null;
  fechaCarta: string | null;
}

export interface VistaSolicitud {
  practica: Practica;
  solicitud: Solicitud;
  vencida: boolean;
}

interface Requisitos {
  datos: { nombre: string; codigo: string; ciclosAprobados: number; creditos: number };
  ciclosMinimos: number;
  creditosMinimos: number;
  cumple: boolean;
}

/** CU-01, CU-02, CU-03 y CU-06: el estudiante solicita su carta de presentación y la descarga. */
@Component({
  selector: 'app-solicitud',
  imports: [DatePipe, FormsModule, RouterLink],
  template: `
    <h2 class="titulo-pagina">Carta de presentación</h2>
    <p class="subtitulo-pagina">Solicítala al Director de Escuela (Art. 18). Se emite en un plazo de 48 horas.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (vista(); as v) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera">
          <h3>Solicitud del {{ v.solicitud.fechaSolicitud | date: 'dd/MM/yyyy HH:mm' }}</h3>
          <span [class]="'estado ' + clase(v.practica.estado)">{{ nombre[v.practica.estado] }}</span>
        </header>
        <div class="tarjeta-cuerpo">
          <dl class="ficha">
            <div><dt>Entidad propuesta</dt><dd>{{ v.practica.entidad ?? 'Por definir' }}</dd></div>
            <div><dt>Ciclos aprobados</dt><dd>{{ v.solicitud.ciclosAprobados }}</dd></div>
            <div><dt>Créditos</dt><dd>{{ v.solicitud.creditos }}</dd></div>
            @if (v.solicitud.numeroCarta) {
              <div><dt>Carta N.°</dt><dd>{{ v.solicitud.numeroCarta }}</dd></div>
            }
          </dl>

          @if (v.practica.estado === 'SOLICITUD_OBSERVADA') {
            <p class="alerta seccion">Observación del Director: {{ v.solicitud.observacion }}</p>
            <div class="formulario seccion">
              <label class="ancho">Entidad propuesta (corregida)
                <input [(ngModel)]="entidad" name="entidad" maxlength="200" />
              </label>
              <div><button class="boton" type="button" (click)="subsanar()">Subsanar y reenviar</button></div>
            </div>
          } @else if (v.solicitud.numeroCarta) {
            <div class="acciones seccion">
              <button class="boton" type="button" (click)="descargarCarta()">Descargar carta (PDF)</button>
              @if (v.practica.estado === 'CARTA_EMITIDA' || v.practica.estado === 'EN_POSTULACION') {
                <a class="boton boton-secundario" routerLink="/plaza">Registrar mi plaza</a>
              }
            </div>
          } @else {
            <p class="seccion">El Director de Escuela está evaluando tu solicitud.</p>
          }
        </div>
      </article>
    } @else if (requisitos(); as r) {
      <article class="tarjeta">
        <header class="tarjeta-cabecera"><h3>Requisitos del Art. 18 b</h3>
          <span class="estado" [class.estado-exito]="r.cumple" [class.estado-error]="!r.cumple">{{ r.cumple ? 'Cumples' : 'No cumples' }}</span>
        </header>
        <div class="tarjeta-cuerpo">
          <p>Según el sistema académico tienes <strong>{{ r.datos.ciclosAprobados }} ciclos aprobados</strong> y
            <strong>{{ r.datos.creditos }} créditos</strong>. Se pide {{ r.ciclosMinimos }} ciclos o {{ r.creditosMinimos }} créditos.</p>
          @if (r.cumple) {
            <div class="formulario">
              <label class="ancho">Entidad donde postularás (opcional)
                <input [(ngModel)]="entidad" name="entidad" maxlength="200" placeholder="Ej.: Empresa Ejemplo S.A.C." />
              </label>
              <div><button class="boton" type="button" (click)="solicitar()">Solicitar carta</button></div>
            </div>
          } @else {
            <p class="alerta">Aún no puedes solicitar la carta. Consulta con tu Escuela si tus datos académicos no están actualizados.</p>
          }
        </div>
      </article>
    } @else if (sinPractica()) {
      <p class="aviso">No figuras en el sistema académico.</p>
    }
  `,
})
export class SolicitudCarta {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly vista = signal<VistaSolicitud | null>(null);
  protected readonly requisitos = signal<Requisitos | null>(null);
  protected readonly sinPractica = signal(false);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected entidad = '';

  constructor() {
    this.cargar();
  }

  protected solicitar(): void {
    this.enviar(this.http.post<VistaSolicitud>(`${API_URL}/practicas/yo/solicitud`, { entidadPropuesta: this.entidad }),
      'Solicitud enviada al Director de Escuela.');
  }

  protected subsanar(): void {
    this.enviar(this.http.put<VistaSolicitud>(`${API_URL}/practicas/yo/solicitud`, { entidadPropuesta: this.entidad }),
      'Solicitud subsanada y reenviada.');
  }

  protected descargarCarta(): void {
    this.http.get(`${API_URL}/practicas/yo/carta`, { responseType: 'blob' })
      .subscribe((pdf) => descargar(pdf, 'carta-presentacion.pdf'));
  }

  private enviar(peticion: Observable<VistaSolicitud>, ok: string): void {
    this.error.set('');
    peticion.subscribe({
      next: (v) => { this.vista.set(v); this.mensaje.set(ok); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo enviar la solicitud.'),
    });
  }

  private cargar(): void {
    this.http.get<VistaSolicitud>(`${API_URL}/practicas/yo/solicitud`).subscribe({
      next: (v) => { this.vista.set(v); this.entidad = v.practica.entidad ?? ''; },
      error: (r: HttpErrorResponse) => {
        if (r.status === 409 && r.error?.detail?.includes('no tiene solicitud')) {
          this.mensaje.set('Tu práctica ya está registrada sin solicitud de carta (por ejemplo, la validaste por el Art. 28). No necesitas una carta de presentación.');
          return;
        }
        this.http.get<Requisitos>(`${API_URL}/practicas/yo/requisitos`).subscribe({
          next: (req) => this.requisitos.set(req),
          error: () => this.sinPractica.set(true),
        });
      },
    });
  }
}
