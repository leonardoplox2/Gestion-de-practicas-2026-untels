import { Practica } from './practica';

export interface Plaza {
  practicaId: number;
  ruc: string;
  razonSocial: string;
  direccion: string | null;
  area: string;
  jefeInmediato: string;
  fechaInicio: string;
  fechaFin: string;
  trabajoActual: boolean;
  fechaCompromiso: string | null;
  entidadApta: boolean | null;
  motivoRechazo: string | null;
  tipoDocumento: 'CONVENIO' | 'CARTA_ACEPTACION' | null;
  numeroDocumento: string | null;
  fechaDocumento: string | null;
  fechaFicha: string | null;
  docenteSupervisor: string | null;
}

export interface VistaPlaza {
  practica: Practica;
  plaza: Plaza | null;
  supervisorNombre: string | null;
}

/** Paso pendiente de la formalización, en palabras. */
export function pasoPendiente(v: VistaPlaza): string {
  const p = v.plaza;
  if (!p) return 'Registrar plaza';
  if (v.practica.estado === 'CARTA_EMITIDA' && p.entidadApta === false) return 'Entidad rechazada: registrar otra';
  if (v.practica.estado === 'EN_POSTULACION') {
    if (p.entidadApta === null) return 'Verificar entidad (Art. 20)';
    if (!p.fechaCompromiso) return 'Firma de la carta de compromiso';
    return 'Registrar convenio o carta de aceptación';
  }
  if (v.practica.estado === 'FORMALIZADA') return p.fechaFicha ? 'Asignar docente supervisor' : 'Registrar ficha F-04';
  return 'Formalizada';
}
