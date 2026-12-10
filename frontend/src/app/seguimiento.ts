import { Practica } from './practica';
import { Plaza } from './plaza';

export interface RegistroHoras { id: number; fecha: string; horas: number; actividad: string; }
export interface Monitoreo { id: number; fecha: string; modalidad: string; observacion: string; docente: string; }
export interface Incidencia {
  id: number; practicaId: number; tipo: 'INCIDENCIA' | 'ABANDONO'; descripcion: string; reportadoPor: string;
  fecha: string; estado: 'ABIERTA' | 'SANCIONADA' | 'ARCHIVADA'; resolucion: string | null;
}
export interface Avance {
  practica: Practica; registros: RegistroHoras[]; total: number; horasMinimas: number;
  horasMaxDia: number; horasMaxSemana: number; certificada: boolean;
}
export interface Seguimiento {
  avance: Avance; plaza: Plaza | null; supervisorNombre: string | null; monitoreos: Monitoreo[]; incidencias: Incidencia[];
}

export function porcentaje(a: Avance): number {
  return Math.min(100, Math.round((a.total / a.horasMinimas) * 100));
}
