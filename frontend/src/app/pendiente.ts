import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-pendiente',
  imports: [RouterLink],
  template: `
    <h2 class="titulo-pagina">En construcción</h2>
    <p class="aviso">Esta pantalla se habilita en las siguientes entregas del sistema. <a routerLink="/">Volver al inicio</a></p>
  `,
})
export class Pendiente {}
