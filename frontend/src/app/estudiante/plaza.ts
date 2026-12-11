import { Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NgTemplateOutlet } from '@angular/common';
import { API_URL } from '../config';
import { NOMBRE_ESTADO, claseEstado, descargar } from '../practica';
import { VistaPlaza, pasoPendiente } from '../plaza';

/** CU-08 (plaza), CU-10 (trabajo actual, Art. 28) y CU-09 (carta de compromiso F-03). */
@Component({
  selector: 'app-plaza',
  imports: [DatePipe, FormsModule, NgTemplateOutlet, RouterLink],
  template: `
    <h2 class="titulo-pagina">Mi plaza de prácticas</h2>
    <p class="subtitulo-pagina">Registra la entidad que te aceptó. La Comisión la verifica y formaliza tu práctica.</p>

    @if (mensaje()) { <p class="confirmacion" role="status">{{ mensaje() }}</p> }
    @if (error()) { <p class="alerta" role="alert">{{ error() }}</p> }

    @if (vista(); as v) {
      @if (v.plaza && v.practica.estado !== 'CARTA_EMITIDA') {
        <article class="tarjeta">
          <header class="tarjeta-cabecera">
            <h3>{{ v.plaza.razonSocial }}</h3>
            <span [class]="'estado ' + clase(v.practica.estado)">{{ nombre[v.practica.estado] }}</span>
          </header>
          <div class="tarjeta-cuerpo">
            <dl class="ficha">
              <div><dt>RUC</dt><dd>{{ v.plaza.ruc }}</dd></div>
              <div><dt>Área</dt><dd>{{ v.plaza.area }}</dd></div>
              <div><dt>Jefe inmediato</dt><dd>{{ v.plaza.jefeInmediato }}</dd></div>
              <div><dt>Periodo</dt><dd>{{ v.plaza.fechaInicio | date: 'dd/MM/yyyy' }} – {{ v.plaza.fechaFin | date: 'dd/MM/yyyy' }}</dd></div>
              <div><dt>Modalidad</dt><dd>{{ v.plaza.trabajoActual ? 'Trabajo actual (Art. 28)' : 'Regular' }}</dd></div>
              <div><dt>Entidad verificada</dt><dd>{{ v.plaza.entidadApta === null ? 'Pendiente' : 'Sí' }}</dd></div>
              @if (v.plaza.numeroDocumento) {
                <div><dt>{{ v.plaza.tipoDocumento === 'CONVENIO' ? 'Convenio' : 'Carta de aceptación' }}</dt><dd>{{ v.plaza.numeroDocumento }}</dd></div>
              }
              @if (v.supervisorNombre) { <div><dt>Docente supervisor</dt><dd>{{ v.supervisorNombre }}</dd></div> }
            </dl>
            <p class="seccion"><strong>Siguiente paso:</strong> {{ paso(v) }}</p>
            <div class="acciones">
              @if (!v.plaza.fechaCompromiso) {
                <label class="juramento"><input type="checkbox" [(ngModel)]="acepto" name="acepto" />
                  Me comprometo a cumplir el reglamento, las normas de la entidad y las indicaciones de mi supervisor (F-03).</label>
                <button class="boton" type="button" [disabled]="!acepto" (click)="firmar()">Firmar carta de compromiso</button>
              } @else {
                <button class="boton boton-secundario" type="button" (click)="descargarCompromiso()">Descargar carta de compromiso (PDF)</button>
              }
            </div>
          </div>
        </article>
      } @else {
        @if (v.plaza?.entidadApta === false) {
          <p class="alerta">La Comisión rechazó {{ v.plaza?.razonSocial }}: {{ v.plaza?.motivoRechazo }}. Registra otra entidad.</p>
        }
        <ng-container *ngTemplateOutlet="formulario" />
      }
    } @else if (sinPractica()) {
      <p class="aviso">Primero solicita tu <a routerLink="/solicitud">Carta de presentación</a>; cuando la entidad te acepte,
        registras aquí la plaza. Si ya trabajas en un área afín, puedes registrarla ahora y pedir que se valide como práctica (Art. 28).</p>
      <ng-container *ngTemplateOutlet="formulario" />
    }

    <ng-template #formulario>
      <article class="tarjeta">
        <header class="tarjeta-cabecera"><h3>Datos de la entidad y la plaza</h3></header>
        <div class="tarjeta-cuerpo">
          <form class="formulario" (ngSubmit)="registrar()">
            <label>RUC <input [(ngModel)]="d.ruc" name="ruc" maxlength="11" inputmode="numeric" required /></label>
            <label class="ancho">Razón social <input [(ngModel)]="d.razonSocial" name="razon" maxlength="200" required /></label>
            <label class="ancho">Dirección <input [(ngModel)]="d.direccion" name="direccion" maxlength="250" /></label>
            <label>Área <input [(ngModel)]="d.area" name="area" maxlength="150" required /></label>
            <label>Jefe inmediato <input [(ngModel)]="d.jefeInmediato" name="jefe" maxlength="150" required /></label>
            <label>Fecha de inicio <input type="date" [(ngModel)]="d.fechaInicio" name="inicio" required /></label>
            <label>Fecha de fin <input type="date" [(ngModel)]="d.fechaFin" name="fin" required /></label>
            <label class="ancho juramento"><input type="checkbox" [(ngModel)]="d.trabajoActual" name="trabajo" />
              Ya trabajo en esta entidad y pido validarlo como práctica (Art. 28)</label>
            <div><button class="boton" type="submit">Registrar plaza</button></div>
          </form>
        </div>
      </article>
    </ng-template>
  `,
  styles: `
    .juramento { display: flex; flex-direction: row; gap: 0.5rem; align-items: center; font-weight: 400; color: var(--texto); }
  `,
})
export class MiPlaza {
  private readonly http = inject(HttpClient);
  protected readonly nombre = NOMBRE_ESTADO;
  protected readonly clase = claseEstado;
  protected readonly paso = pasoPendiente;
  protected readonly vista = signal<VistaPlaza | null>(null);
  protected readonly sinPractica = signal(false);
  protected readonly mensaje = signal('');
  protected readonly error = signal('');
  protected acepto = false;
  protected d = { ruc: '', razonSocial: '', direccion: '', area: '', jefeInmediato: '', fechaInicio: '', fechaFin: '', trabajoActual: false };

  constructor() {
    this.http.get<VistaPlaza>(`${API_URL}/practicas/yo/plaza`).subscribe({
      next: (v) => {
        this.vista.set(v);
        if (v.practica.entidad && !v.plaza) this.d.razonSocial = v.practica.entidad;
      },
      error: () => this.sinPractica.set(true),
    });
  }

  protected registrar(): void {
    this.enviar(this.http.post<VistaPlaza>(`${API_URL}/practicas/yo/plaza`, this.d), 'Plaza registrada. La Comisión verificará la entidad.');
  }

  protected firmar(): void {
    this.enviar(this.http.post<VistaPlaza>(`${API_URL}/practicas/yo/plaza/compromiso`, {}), 'Carta de compromiso firmada.');
  }

  protected descargarCompromiso(): void {
    this.http.get(`${API_URL}/practicas/yo/plaza/compromiso`, { responseType: 'blob' })
      .subscribe((pdf) => descargar(pdf, 'carta-compromiso.pdf'));
  }

  private enviar(peticion: import('rxjs').Observable<VistaPlaza>, ok: string): void {
    this.error.set('');
    peticion.subscribe({
      next: (v) => { this.vista.set(v); this.sinPractica.set(false); this.mensaje.set(ok); },
      error: (r: HttpErrorResponse) => this.error.set(r.error?.detail ?? 'No se pudo guardar.'),
    });
  }
}
