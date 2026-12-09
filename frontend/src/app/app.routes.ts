import { Routes } from '@angular/router';
import { MiPractica } from './estudiante/mi-practica';
import { Inicio } from './inicio';
import { Pendiente } from './pendiente';

export const routes: Routes = [
  { path: '', component: Inicio, title: 'Inicio · Prácticas UNTELS' },
  { path: 'mi-practica', component: MiPractica, title: 'Mi práctica · Prácticas UNTELS' },
  // Pantallas de T6 en adelante.
  { path: '**', component: Pendiente },
];
