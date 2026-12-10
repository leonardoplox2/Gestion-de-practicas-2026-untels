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
};

const MENU_POR_ROL: Record<string, OpcionMenu[]> = {
  ESTUDIANTE: [
    { etiqueta: 'Carta de presentación', descripcion: 'Solicita tu carta F-01 y descárgala', ruta: '/solicitud', icono: ICONOS.carta },
    { etiqueta: 'Mi plaza', descripcion: 'Registra la entidad, firma tu compromiso F-03 o valida tu trabajo (Art. 28)', ruta: '/plaza', icono: ICONOS.plaza },
    { etiqueta: 'Mi práctica', descripcion: 'Datos de tu práctica y estado del informe', ruta: '/mi-practica', icono: ICONOS.practica },
    { etiqueta: 'Presentar informe final', descripcion: 'Sube tu informe F-06 y la declaración jurada', ruta: '/informe', icono: ICONOS.informe },
  ],
  PRESIDENTE_COMISION: [
    { etiqueta: 'Formalización', descripcion: 'Verifica entidades, convenios, fichas y supervisores', ruta: '/comision/formalizacion', icono: ICONOS.formalizar },
    { etiqueta: 'Expedientes por asignar', descripcion: 'Asigna un docente revisor a cada informe', ruta: '/presidente/bandeja', icono: ICONOS.bandeja },
    { etiqueta: 'Memorándums por aprobar', descripcion: 'Aprueba o devuelve al docente el memorándum', ruta: '/presidente/aprobaciones', icono: ICONOS.aprobar },
  ],
  DOCENTE: [
    { etiqueta: 'Informes por revisar', descripcion: 'Revisa el borrador de la IA y confirma las observaciones', ruta: '/docente/bandeja', icono: ICONOS.revisar },
  ],
  SECRETARIA: [
    { etiqueta: 'Memorándums por entregar', descripcion: 'Entrega al estudiante los memorándums aprobados', ruta: '/secretaria/entregas', icono: ICONOS.entregar },
  ],
  DIRECTOR: [
    { etiqueta: 'Solicitudes de carta', descripcion: 'Aprueba u observa las solicitudes y emite la carta F-01', ruta: '/director/solicitudes', icono: ICONOS.carta },
    { etiqueta: 'Formalización', descripcion: 'Prácticas en formalización y asignación de supervisor', ruta: '/comision/formalizacion', icono: ICONOS.formalizar },
  ],
  COMISION: [
    { etiqueta: 'Formalización', descripcion: 'Verifica entidades, convenios, fichas y supervisores', ruta: '/comision/formalizacion', icono: ICONOS.formalizar },
  ],
  ENTIDAD: [
    { etiqueta: 'Mis practicantes', descripcion: 'Registra cartas de aceptación de tus practicantes', ruta: '/entidad/practicantes', icono: ICONOS.plaza },
  ],
  ADMIN: [
    { etiqueta: 'Parámetros del reglamento', descripcion: 'Plazos, umbrales y banco de observaciones', ruta: '/admin/parametros', icono: ICONOS.parametros },
  ],
};

const NOMBRE_ROL: Record<string, string> = {
  ESTUDIANTE: 'Estudiante',
  PRESIDENTE_COMISION: 'Presidente de Comisión',
  DOCENTE: 'Docente revisor',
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
