/** Contratos del servicio practicas para el expediente del informe final. */
export type EstadoExpediente = 'POR_ASIGNAR' | 'EN_REVISION' | 'EN_APROBACION' | 'APROBADO' | 'ENTREGADO';

export interface Expediente {
  id: number;
  estado: EstadoExpediente;
  fechaPresentacion: string;
  fueraDePlazo: boolean;
  docenteRevisor: string | null;
  resultado: EstadoObservacion | null;
  fechaEntrega: string | null;
  expedienteAnteriorId: number | null;
}

/** Con el memorándum OBSERVADO ya entregado, el estudiante puede presentar el informe corregido. */
export function puedeCorregir(e: Expediente | null): boolean {
  return e?.estado === 'ENTREGADO' && e.resultado === 'OBSERVADO';
}

export interface ResumenExpediente {
  id: number;
  estudianteNombre: string;
  codigoEstudiante: string;
  entidad: string;
  fechaPresentacion: string;
  fueraDePlazo: boolean;
  estado: EstadoExpediente;
  docenteRevisor: string | null;
  docenteNombre: string | null;
  resultado: EstadoObservacion | null;
  comentarioDevolucion: string | null;
  expedienteAnteriorId: number | null;
}

export const ESTADO_LEGIBLE: Record<EstadoExpediente, string> = {
  POR_ASIGNAR: 'Derivado a la Comisión',
  EN_REVISION: 'En revisión del docente',
  EN_APROBACION: 'En aprobación del Presidente',
  APROBADO: 'Aprobado, por entregar',
  ENTREGADO: 'Memorándum entregado',
};

export type EstadoObservacion = 'CONFORME' | 'OBSERVADO';

export interface Observacion {
  id: number;
  numero: number;
  codigoCriterio: string | null;
  seccion: string;
  estado: EstadoObservacion;
  texto: string;
  origen: 'IA' | 'DOCENTE';
  generadoPor: string | null;
  decision: DecisionDocente;
  estadoIa: EstadoObservacion | null;
  textoIa: string | null;
}

export type DecisionDocente = 'PENDIENTE' | 'CONFIRMADA' | 'MODIFICADA' | 'AGREGADA' | 'ELIMINADA';

export const DECISION_LEGIBLE: Record<DecisionDocente, string> = {
  PENDIENTE: 'Por revisar',
  CONFIRMADA: 'Confirmada',
  MODIFICADA: 'Modificada',
  AGREGADA: 'Agregada',
  ELIMINADA: 'Eliminada',
};
