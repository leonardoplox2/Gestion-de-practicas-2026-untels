import { Component, computed, inject, input, OnDestroy, OnInit, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NgTemplateOutlet } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { DECISION_LEGIBLE, EstadoObservacion, Observacion, ResumenExpediente } from '../expediente';

interface Edicion {
  id: number | null; // null = observación nueva
  seccion: string;
  estado: EstadoObservacion;
  texto: string;
}

/** CU-41 + CU-42: el docente revisa el borrador de la IA; confirma, modifica, agrega o elimina. */
@Component({
  selector: 'app-revisar-expediente',
  imports: [DatePipe, FormsModule, NgTemplateOutlet, RouterLink],
  templateUrl: './revisar-expediente.html',
  styleUrl: './revisar-expediente.css',
})
export class RevisarExpediente implements OnInit, OnDestroy {
  private readonly http = inject(HttpClient);
  readonly id = input.required<string>();

  protected readonly decisionLegible = DECISION_LEGIBLE;
  protected readonly expediente = signal<ResumenExpediente | null>(null);
  protected readonly observaciones = signal<Observacion[]>([]);
  protected readonly edicion = signal<Edicion | null>(null);
  protected readonly error = signal('');

  protected readonly vigentes = computed(() => this.observaciones().filter((o) => o.decision !== 'ELIMINADA'));
  protected readonly conformes = computed(() => this.vigentes().filter((o) => o.estado === 'CONFORME').length);
  protected readonly observadas = computed(() => this.vigentes().length - this.conformes());
  protected readonly pendientes = computed(() => this.observaciones().filter((o) => o.decision === 'PENDIENTE').length);
  protected readonly enRevision = computed(() => this.expediente()?.estado === 'EN_REVISION');
  protected readonly enviado = signal(false);
  protected readonly generadoPor = computed(() => this.observaciones().find((o) => o.generadoPor)?.generadoPor ?? '');
  private espera?: ReturnType<typeof setInterval>;

  private get base(): string {
    return `${API_URL}/practicas/expedientes/${this.id()}`;
  }

  ngOnInit(): void {
    this.http.get<ResumenExpediente>(this.base).subscribe((e) => this.expediente.set(e));
    this.cargar();
    // Mientras la IA trabaja, se consulta cada 3 segundos.
    this.espera = setInterval(() => (this.observaciones().length ? this.ngOnDestroy() : this.cargar()), 3000);
  }

  ngOnDestroy(): void {
    clearInterval(this.espera);
  }

  protected abrirInforme(): void {
    this.http
      .get(`${this.base}/informe`, { responseType: 'blob' })
      .subscribe((pdf) => window.open(URL.createObjectURL(pdf), '_blank'));
  }

  /** CU-13: el memorándum se genera en el servicio documentos; mientras se revisa sale como borrador. */
  protected verMemorandum(): void {
    this.error.set('');
    this.http.get(`${this.base}/memorandum`, { responseType: 'blob' }).subscribe({
      next: (pdf) => window.open(URL.createObjectURL(pdf), '_blank'),
      error: () => this.error.set('No se pudo generar el memorándum. ¿Está corriendo el servicio documentos?'),
    });
  }

  protected verMemorandumAnterior(id: number): void {
    this.http
      .get(`${API_URL}/practicas/expedientes/${id}/memorandum`, { responseType: 'blob' })
      .subscribe((pdf) => window.open(URL.createObjectURL(pdf), '_blank'));
  }

  protected enviar(): void {
    this.error.set('');
    this.http.post<ResumenExpediente>(`${this.base}/envio`, {}).subscribe({
      next: (e) => {
        this.expediente.set(e);
        this.enviado.set(true);
      },
      error: (r) => this.mostrarError(r),
    });
  }

  protected confirmar(o: Observacion): void {
    this.reemplazar(this.http.post<Observacion>(`${this.base}/observaciones/${o.id}/confirmacion`, {}));
  }

  protected eliminar(o: Observacion): void {
    this.reemplazar(this.http.delete<Observacion>(`${this.base}/observaciones/${o.id}`));
  }

  protected confirmarPendientes(): void {
    this.http.post<Observacion[]>(`${this.base}/observaciones/confirmacion`, {}).subscribe({
      next: (lista) => this.observaciones.set(lista),
      error: (r) => this.mostrarError(r),
    });
  }

  protected editar(o: Observacion): void {
    this.edicion.set({ id: o.id, seccion: o.seccion, estado: o.estado, texto: o.texto });
  }

  protected nueva(): void {
    this.edicion.set({ id: null, seccion: '', estado: 'OBSERVADO', texto: '' });
  }

  protected guardar(e: Edicion): void {
    if (e.id === null) {
      this.http.post<Observacion>(`${this.base}/observaciones`, e).subscribe({
        next: (o) => {
          this.observaciones.update((lista) => [...lista, o]);
          this.edicion.set(null);
        },
        error: (r) => this.mostrarError(r),
      });
    } else {
      this.reemplazar(this.http.put<Observacion>(`${this.base}/observaciones/${e.id}`, e), () => this.edicion.set(null));
    }
  }

  private reemplazar(peticion: Observable<Observacion>, despues?: () => void): void {
    this.error.set('');
    peticion.subscribe({
      next: (o) => {
        this.observaciones.update((lista) => lista.map((x) => (x.id === o.id ? o : x)));
        despues?.();
      },
      error: (r) => this.mostrarError(r),
    });
  }

  private mostrarError(r: HttpErrorResponse): void {
    this.error.set(r.error?.detail ?? 'No se pudo guardar el cambio.');
  }

  private cargar(): void {
    this.http.get<Observacion[]>(`${this.base}/observaciones`).subscribe((o) => this.observaciones.set(o));
  }
}
