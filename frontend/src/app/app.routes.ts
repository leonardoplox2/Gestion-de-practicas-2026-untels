import { Routes } from '@angular/router';
import { MiPractica } from './estudiante/mi-practica';
import { Inicio } from './inicio';
import { Pendiente } from './pendiente';
import { PresentarInforme } from './estudiante/presentar-informe';
import { BandejaPresidente } from './presidente/bandeja';

export const routes: Routes = [
  { path: '', component: Inicio, title: 'Inicio · Prácticas UNTELS' },
  { path: 'mi-practica', component: MiPractica, title: 'Mi práctica · Prácticas UNTELS' },
  { path: 'informe', component: PresentarInforme, title: 'Informe final · Prácticas UNTELS' },
  { path: 'presidente/bandeja', component: BandejaPresidente, title: 'Expedientes · Prácticas UNTELS' },
  // Pantallas de T7 en adelante.
  { path: '**', component: Pendiente },
];
