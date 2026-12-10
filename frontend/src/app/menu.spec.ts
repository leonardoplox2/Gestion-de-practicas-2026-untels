import { nombresDeRoles, opcionesDeMenu } from './menu';

describe('opcionesDeMenu', () => {
  it('el estudiante y el presidente ven menús distintos', () => {
    const estudiante = opcionesDeMenu(['ESTUDIANTE']).map((o) => o.ruta);
    const presidente = opcionesDeMenu(['PRESIDENTE_COMISION']).map((o) => o.ruta);

    expect(estudiante).toContain('/mi-practica');
    expect(presidente).toEqual(['/presidente/bandeja', '/presidente/aprobaciones']);
    expect(estudiante).not.toContain('/presidente/bandeja');
  });

  it('el Director de Escuela ve las solicitudes de carta', () => {
    expect(opcionesDeMenu(['DIRECTOR']).map((o) => o.ruta)).toContain('/director/solicitudes');
    expect(nombresDeRoles(['DIRECTOR'])).toBe('Director de Escuela');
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
