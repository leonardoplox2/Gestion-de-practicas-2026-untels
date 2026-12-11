import { signal } from '@angular/core';
import { Paginado, POR_PAGINA } from './tabla-paginada';

const filas = (n: number) =>
  Array.from({ length: n }, (_, i) => ({ id: i + 1, practica: { estudianteNombre: i === 40 ? 'Carla Ramos' : `Estudiante ${i + 1}`, entidad: 'Empresa SAC' } }));

describe('Paginado', () => {
  it('reparte la lista en páginas de 30 y no pasa de la última', () => {
    const tabla = new Paginado(() => filas(65));
    expect(POR_PAGINA).toBe(30);
    expect(tabla.paginas()).toBe(3);
    expect(tabla.visibles().length).toBe(30);
    tabla.irA(3);
    expect(tabla.visibles().length).toBe(5);
    tabla.irA(9);
    expect(tabla.pagina()).toBe(3);
  });

  it('busca también dentro de los datos anidados y vuelve a la página 1', () => {
    const tabla = new Paginado(() => filas(65));
    tabla.irA(2);
    tabla.buscar('carla');
    expect(tabla.pagina()).toBe(1);
    expect(tabla.visibles().map((f) => f.id)).toEqual([41]);
  });

  it('se actualiza cuando cambia la lista de origen', () => {
    const lista = signal(filas(10));
    const tabla = new Paginado(() => lista());
    expect(tabla.paginas()).toBe(1);
    lista.set(filas(31));
    expect(tabla.paginas()).toBe(2);
  });
});
