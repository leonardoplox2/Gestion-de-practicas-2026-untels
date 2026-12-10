import { Routes } from '@angular/router';
import { MiPractica } from './estudiante/mi-practica';
import { Inicio } from './inicio';
import { Pendiente } from './pendiente';
import { PresentarInforme } from './estudiante/presentar-informe';
import { BandejaPresidente } from './presidente/bandeja';
import { Aprobaciones } from './presidente/aprobaciones';
import { Entregas } from './secretaria/entregas';
import { BandejaDocente } from './docente/bandeja';
import { RevisarExpediente } from './docente/revisar-expediente';

export const routes: Routes = [
  { path: '', component: Inicio, title: 'Inicio · Prácticas UNTELS' },
  { path: 'mi-practica', component: MiPractica, title: 'Mi práctica · Prácticas UNTELS' },
  { path: 'informe', component: PresentarInforme, title: 'Informe final · Prácticas UNTELS' },
  { path: 'presidente/bandeja', component: BandejaPresidente, title: 'Expedientes · Prácticas UNTELS' },
  { path: 'presidente/aprobaciones', component: Aprobaciones, title: 'Aprobaciones · Prácticas UNTELS' },
  { path: 'secretaria/entregas', component: Entregas, title: 'Entregas · Prácticas UNTELS' },
  { path: 'docente/bandeja', component: BandejaDocente, title: 'Informes por revisar · Prácticas UNTELS' },
  { path: 'docente/expediente/:id', component: RevisarExpediente, title: 'Revisión · Prácticas UNTELS' },
  // Pantallas de T10 en adelante.
  { path: '**', component: Pendiente },
];
