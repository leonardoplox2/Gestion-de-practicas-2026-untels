/** Opciones del menú según los roles del token de Keycloak (realm_access.roles). */
export interface OpcionMenu {
  etiqueta: string;
  ruta: string;
}

const MENU_POR_ROL: Record<string, OpcionMenu[]> = {
  ESTUDIANTE: [
    { etiqueta: 'Mi práctica', ruta: '/mi-practica' },
    { etiqueta: 'Presentar informe final', ruta: '/informe' },
  ],
  PRESIDENTE_COMISION: [{ etiqueta: 'Expedientes por asignar', ruta: '/presidente/bandeja' }],
  DOCENTE: [{ etiqueta: 'Informes por revisar', ruta: '/docente/bandeja' }],
  SECRETARIA: [{ etiqueta: 'Memorándums por entregar', ruta: '/secretaria/entregas' }],
  ADMIN: [{ etiqueta: 'Parámetros del reglamento', ruta: '/admin/parametros' }],
};

export function opcionesDeMenu(roles: readonly string[]): OpcionMenu[] {
  return roles.flatMap((rol) => MENU_POR_ROL[rol] ?? []);
}
