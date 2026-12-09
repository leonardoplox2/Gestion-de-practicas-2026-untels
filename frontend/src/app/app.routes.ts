import { Routes } from '@angular/router';
import { MiPractica } from './estudiante/mi-practica';
import { Pendiente } from './pendiente';

export const routes: Routes = [
  { path: 'mi-practica', component: MiPractica },
  // Pantallas de T6 en adelante.
  { path: '**', component: Pendiente },
];
