import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { API_URL } from '../config';
import { Sesion } from '../sesion';
import { Usuarios } from './usuarios';

const cuentas = (n: number) =>
  Array.from({ length: n }, (_, i) => ({
    id: `id${i}`, usuario: `usuario${i + 1}.demo`, nombre: 'Nombre', apellido: `Apellido${i + 1}`,
    correo: `u${i + 1}@sgpp.test`, roles: ['ESTUDIANTE'], habilitado: true,
  }));

describe('Usuarios (CU-36)', () => {
  function crear(n: number) {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), { provide: Sesion, useValue: { usuario: 'admin.demo' } }],
    });
    const fixture = TestBed.createComponent(Usuarios);
    TestBed.inject(HttpTestingController).expectOne(`${API_URL}/practicas/admin/usuarios`).flush(cuentas(n));
    fixture.detectChanges();
    return fixture;
  }

  it('muestra 30 cuentas por página y pasa a la siguiente', () => {
    const fixture = crear(65);
    const filas = () => fixture.nativeElement.querySelectorAll('tbody tr').length;
    expect(filas()).toBe(30);
    expect(fixture.nativeElement.textContent).toContain('Página 1 de 3');

    const siguiente = [...fixture.nativeElement.querySelectorAll('nav button')].find((b: HTMLButtonElement) => b.textContent?.includes('Siguiente'));
    siguiente.click();
    siguiente.click();
    fixture.detectChanges();
    expect(filas()).toBe(5);
    expect(fixture.nativeElement.textContent).toContain('Página 3 de 3');
  });

  it('con 30 cuentas o menos no muestra la paginación', () => {
    const fixture = crear(12);
    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
  });
});
