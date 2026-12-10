/** Opciones del menú según los roles del token de Keycloak (realm_access.roles). */
export interface OpcionMenu {
  etiqueta: string;
  descripcion: string;
  ruta: string;
  /** Trazo SVG (viewBox 0 0 24 24) del ícono. */
  icono: string;
}

const ICONOS = {
  practica: 'M4 6h16M4 6v12h16V6M8 10h8M8 14h5',
  informe: 'M7 3h7l5 5v13H7zM14 3v5h5M10 13h6M10 17h6',
  bandeja: 'M4 13l2-8h12l2 8M4 13v6h16v-6M4 13h5l1 2h4l1-2h5',
  revisar: 'M9 12l2 2 4-4M5 4h14v16H5z',
  aprobar: 'M5 13l4 4L19 7',
  entregar: 'M3 7l9 6 9-6M3 7v10h18V7M3 7h18',
  parametros: 'M12 8a4 4 0 100 8 4 4 0 000-8zM12 2v3M12 19v3M2 12h3M19 12h3',
  carta: 'M4 5h16v14H4zM4 5l8 7 8-7',
  plaza: 'M3 21h18M5 21V7l7-4 7 4v14M9 21v-6h6v6',
  formalizar: 'M9 11l3 3 8-8M20 12v7H4V5h11',
  reloj: 'M12 7v5l3 2M12 3a9 9 0 100 18 9 9 0 000-18z',
  supervisar: 'M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12zM12 9a3 3 0 100 6 3 3 0 000-6z',
  reunion: 'M7 4v3M17 4v3M4 8h16v12H4zM8 12h3M8 16h6',
  alerta: 'M12 3l10 18H2zM12 10v5M12 18v.01',
  sello: 'M12 3l2.5 5 5.5.8-4 3.9.9 5.5L12 15.6 7.1 18.2 8 12.7 4 8.8l5.5-.8z',
  plazo: 'M12 7v5l3 2M4 4l3 3M20 4l-3 3M12 3a9 9 0 100 18 9 9 0 000-18z',
  reporte: 'M4 20h16M7 16V10M12 16V5M17 16v-4',
  usuarios: 'M9 11a4 4 0 100-8 4 4 0 000 8zM2 21v-1a6 6 0 0112 0v1M16 3.5a4 4 0 010 7.5M22 21v-1a6 6 0 00-4-5.6',
  banco: 'M4 4h12a4 4 0 014 4v12H8a4 4 0 01-4-4zM8 9h8M8 13h6',
  candado: 'M6 11h12v10H6zM8 11V7a4 4 0 018 0v4',
  caso: 'M9 9a3 3 0 115 2c-1 .7-2 1.3-2 3M12 17v.01M12 3a9 9 0 100 18 9 9 0 000-18z',
};

const REPORTES: OpcionMenu = { etiqueta: 'Reportes', descripcion: 'Prácticas, horas, informes e incidencias por periodo', ruta: '/reportes', icono: ICONOS.reporte };
const CASOS: OpcionMenu = { etiqueta: 'Casos no contemplados', descripcion: 'Registra y resuelve lo que el reglamento no prevé', ruta: '/casos', icono: ICONOS.caso };

const MENU_POR_ROL: Record<string, OpcionMenu[]> = {
  ESTUDIANTE: [
    { etiqueta: 'Carta de presentación', descripcion: 'Solicita tu carta F-01 y descárgala', ruta: '/solicitud', icono: ICONOS.carta },
    { etiqueta: 'Mi plaza', descripcion: 'Registra la entidad, firma tu compromiso F-03 o valida tu trabajo (Art. 28)', ruta: '/plaza', icono: ICONOS.plaza },
    { etiqueta: 'Horas y actividades', descripcion: 'Registra tus horas diarias y descarga tu certificado F-05', ruta: '/horas', icono: ICONOS.reloj },
    { etiqueta: 'Mi práctica', descripcion: 'Datos de tu práctica y estado del informe', ruta: '/mi-practica', icono: ICONOS.practica },
    { etiqueta: 'Presentar informe final', descripcion: 'Sube tu informe F-06 y la declaración jurada', ruta: '/informe', icono: ICONOS.informe },
  ],
  PRESIDENTE_COMISION: [
    { etiqueta: 'Formalización', descripcion: 'Verifica entidades, convenios, fichas y supervisores', ruta: '/comision/formalizacion', icono: ICONOS.formalizar },
    { etiqueta: 'Reuniones', descripcion: 'Convoca a los docentes supervisores', ruta: '/reuniones', icono: ICONOS.reunion },
    { etiqueta: 'Expedientes por asignar', descripcion: 'Asigna un docente revisor a cada informe', ruta: '/presidente/bandeja', icono: ICONOS.bandeja },
    { etiqueta: 'Memorándums por aprobar', descripcion: 'Aprueba o devuelve al docente el memorándum', ruta: '/presidente/aprobaciones', icono: ICONOS.aprobar },
    { etiqueta: 'Dictámenes', descripcion: 'Emite el dictamen de los informes conformes', ruta: '/cierres', icono: ICONOS.sello },
    { etiqueta: 'Banco de observaciones', descripcion: 'Criterios que usa la IA para revisar el informe', ruta: '/presidente/banco', icono: ICONOS.banco },
    REPORTES,
  ],
  DOCENTE: [
    { etiqueta: 'Prácticas que superviso', descripcion: 'Horas, monitoreos e incidencias de tus practicantes', ruta: '/docente/supervision', icono: ICONOS.supervisar },
    { etiqueta: 'Reuniones', descripcion: 'Reuniones de supervisores convocadas por la Comisión', ruta: '/reuniones', icono: ICONOS.reunion },
    { etiqueta: 'Informes por revisar', descripcion: 'Revisa el borrador de la IA y confirma las observaciones', ruta: '/docente/bandeja', icono: ICONOS.revisar },
  ],
  SECRETARIA: [
    { etiqueta: 'Memorándums por entregar', descripcion: 'Entrega al estudiante los memorándums aprobados', ruta: '/secretaria/entregas', icono: ICONOS.entregar },
  ],
  DIRECTOR: [
    { etiqueta: 'Solicitudes de carta', descripcion: 'Aprueba u observa las solicitudes y emite la carta F-01', ruta: '/director/solicitudes', icono: ICONOS.carta },
    { etiqueta: 'Formalización', descripcion: 'Prácticas en formalización y asignación de supervisor', ruta: '/comision/formalizacion', icono: ICONOS.formalizar },
    { etiqueta: 'Ampliaciones de plazo', descripcion: 'Resuelve la ampliación del informe final (Art. 30)', ruta: '/director/ampliaciones', icono: ICONOS.plazo },
    { etiqueta: 'Constancias', descripcion: 'Emite la constancia de PPP tras el dictamen', ruta: '/cierres', icono: ICONOS.sello },
    { etiqueta: 'Incidencias y sanciones', descripcion: 'Sanciona o archiva las incidencias reportadas', ruta: '/director/incidencias', icono: ICONOS.alerta },
    CASOS,
    REPORTES,
  ],
  COMISION: [
    { etiqueta: 'Formalización', descripcion: 'Verifica entidades, convenios, fichas y supervisores', ruta: '/comision/formalizacion', icono: ICONOS.formalizar },
    { etiqueta: 'Reuniones', descripcion: 'Convoca a los docentes supervisores', ruta: '/reuniones', icono: ICONOS.reunion },
    { etiqueta: 'Incidencias', descripcion: 'Incidencias y abandonos reportados', ruta: '/director/incidencias', icono: ICONOS.alerta },
    REPORTES,
  ],
  COORDINADOR: [CASOS, REPORTES],
  ENTIDAD: [
    { etiqueta: 'Mis practicantes', descripcion: 'Cartas de aceptación, incidencias y certificados F-05', ruta: '/entidad/practicantes', icono: ICONOS.plaza },
  ],
  ADMIN: [
    { etiqueta: 'Usuarios y roles', descripcion: 'Crea cuentas, cambia roles y deshabilita accesos', ruta: '/admin/usuarios', icono: ICONOS.usuarios },
    { etiqueta: 'Parámetros del reglamento', descripcion: 'Plazos y umbrales de los Art. 18, 21, 29 y 30', ruta: '/admin/parametros', icono: ICONOS.parametros },
    { etiqueta: 'Auditoría de accesos', descripcion: 'Intentos de acceso denegados', ruta: '/admin/auditoria', icono: ICONOS.candado },
  ],
};

const NOMBRE_ROL: Record<string, string> = {
  ESTUDIANTE: 'Estudiante',
  PRESIDENTE_COMISION: 'Presidente de Comisión',
  DOCENTE: 'Docente',
  SECRETARIA: 'Secretaría',
  ADMIN: 'Administrador',
  DIRECTOR: 'Director de Escuela',
  COMISION: 'Comisión de Prácticas',
  ENTIDAD: 'Entidad receptora',
  COORDINADOR: 'Coordinador académico',
};

export function opcionesDeMenu(roles: readonly string[]): OpcionMenu[] {
  return roles.flatMap((rol) => MENU_POR_ROL[rol] ?? []);
}

export function nombresDeRoles(roles: readonly string[]): string {
  return roles.map((rol) => NOMBRE_ROL[rol]).filter(Boolean).join(' · ');
}
