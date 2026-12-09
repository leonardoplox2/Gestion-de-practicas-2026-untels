/** Contratos del servicio practicas para el expediente del informe final. */
export type EstadoExpediente = 'POR_ASIGNAR' | 'EN_REVISION';

export interface Expediente {
  id: number;
  estado: EstadoExpediente;
  fechaPresentacion: string;
  fueraDePlazo: boolean;
  docenteRevisor: string | null;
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
}

export const ESTADO_LEGIBLE: Record<EstadoExpediente, string> = {
  POR_ASIGNAR: 'Derivado a la Comisión',
  EN_REVISION: 'En revisión del docente',
};
