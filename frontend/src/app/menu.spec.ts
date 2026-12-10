import { nombresDeRoles, opcionesDeMenu } from './menu';

describe('opcionesDeMenu', () => {
  it('el estudiante y el presidente ven menús distintos', () => {
    const estudiante = opcionesDeMenu(['ESTUDIANTE']).map((o) => o.ruta);
    const presidente = opcionesDeMenu(['PRESIDENTE_COMISION']).map((o) => o.ruta);

    expect(estudiante).toContain('/mi-practica');
    expect(presidente).toContain('/presidente/bandeja');
    expect(estudiante).not.toContain('/presidente/bandeja');
  });

  it('el Director de Escuela ve las solicitudes de carta', () => {
    expect(opcionesDeMenu(['DIRECTOR']).map((o) => o.ruta)).toContain('/director/solicitudes');
    expect(nombresDeRoles(['DIRECTOR'])).toBe('Director de Escuela');
  });

  it('el Coordinador resuelve casos y el Administrador gestiona usuarios (CU-36, CU-38)', () => {
    expect(opcionesDeMenu(['COORDINADOR']).map((o) => o.ruta)).toEqual(['/casos', '/reportes']);
    expect(opcionesDeMenu(['ADMIN']).map((o) => o.ruta)).toContain('/admin/usuarios');
  });

  it('ignora roles técnicos de Keycloak', () => {
    expect(opcionesDeMenu(['offline_access', 'uma_authorization'])).toEqual([]);
  });
});

describe('nombresDeRoles', () => {
  it('muestra el nombre legible del rol y omite los técnicos', () => {
    expect(nombresDeRoles(['offline_access', 'PRESIDENTE_COMISION'])).toBe('Presidente de Comisión');
  });
});
