/** Práctica tal como la devuelve el servicio practicas. */
export interface Practica {
  id: number;
  estudianteUsuario: string;
  estudianteNombre: string;
  codigoEstudiante: string;
  entidad: string | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  horas: number;
  estado: EstadoPractica;
}

export type EstadoPractica =
  | 'SOLICITADA'
  | 'SOLICITUD_OBSERVADA'
  | 'CARTA_EMITIDA'
  | 'EN_POSTULACION'
  | 'FORMALIZADA'
  | 'EN_CURSO'
  | 'CONCLUIDA'
  | 'CON_CONSTANCIA'
  | 'ANULADA'
  | 'SIN_VALIDEZ';

export const NOMBRE_ESTADO: Record<EstadoPractica, string> = {
  SOLICITADA: 'Carta solicitada',
  SOLICITUD_OBSERVADA: 'Solicitud observada',
  CARTA_EMITIDA: 'Carta emitida',
  EN_POSTULACION: 'En postulación',
  FORMALIZADA: 'Formalizada',
  EN_CURSO: 'En curso',
  CONCLUIDA: 'Concluida',
  CON_CONSTANCIA: 'Con constancia',
  ANULADA: 'Anulada',
  SIN_VALIDEZ: 'Sin validez',
};

/** Estados en verde; los terminales negativos en rojo; el resto pendiente. */
export function claseEstado(estado: EstadoPractica): string {
  if (estado === 'CONCLUIDA' || estado === 'CON_CONSTANCIA' || estado === 'CARTA_EMITIDA' || estado === 'FORMALIZADA') {
    return 'estado-exito';
  }
  return estado === 'ANULADA' || estado === 'SIN_VALIDEZ' ? 'estado-error' : 'estado-pendiente';
}

/** Abre la descarga de un PDF recibido como blob. */
export function descargar(pdf: Blob, nombre: string): void {
  const enlace = document.createElement('a');
  enlace.href = URL.createObjectURL(pdf);
  enlace.download = nombre;
  enlace.click();
  URL.revokeObjectURL(enlace.href);
}
