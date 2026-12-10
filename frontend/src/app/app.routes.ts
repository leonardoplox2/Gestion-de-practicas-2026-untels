import { Routes } from '@angular/router';
import { Inicio } from './inicio';

export const routes: Routes = [
  { path: '', component: Inicio, title: 'Inicio · Prácticas UNTELS' },
  { path: 'mi-practica', loadComponent: () => import('./estudiante/mi-practica').then((m) => m.MiPractica), title: 'Mi práctica · Prácticas UNTELS' },
  { path: 'informe', loadComponent: () => import('./estudiante/presentar-informe').then((m) => m.PresentarInforme), title: 'Informe final · Prácticas UNTELS' },
  { path: 'presidente/bandeja', loadComponent: () => import('./presidente/bandeja').then((m) => m.BandejaPresidente), title: 'Expedientes · Prácticas UNTELS' },
  { path: 'presidente/aprobaciones', loadComponent: () => import('./presidente/aprobaciones').then((m) => m.Aprobaciones), title: 'Aprobaciones · Prácticas UNTELS' },
  { path: 'secretaria/entregas', loadComponent: () => import('./secretaria/entregas').then((m) => m.Entregas), title: 'Entregas · Prácticas UNTELS' },
  { path: 'docente/bandeja', loadComponent: () => import('./docente/bandeja').then((m) => m.BandejaDocente), title: 'Informes por revisar · Prácticas UNTELS' },
  { path: 'docente/expediente/:id', loadComponent: () => import('./docente/revisar-expediente').then((m) => m.RevisarExpediente), title: 'Revisión · Prácticas UNTELS' },
  { path: 'solicitud', loadComponent: () => import('./estudiante/solicitud').then((m) => m.SolicitudCarta), title: 'Carta de presentación · Prácticas UNTELS' },
  { path: 'director/solicitudes', loadComponent: () => import('./director/solicitudes').then((m) => m.SolicitudesDirector), title: 'Solicitudes · Prácticas UNTELS' },
  { path: 'plaza', loadComponent: () => import('./estudiante/plaza').then((m) => m.MiPlaza), title: 'Mi plaza · Prácticas UNTELS' },
  { path: 'comision/formalizacion', loadComponent: () => import('./comision/formalizacion').then((m) => m.Formalizacion), title: 'Formalización · Prácticas UNTELS' },
  { path: 'entidad/practicantes', loadComponent: () => import('./entidad/practicantes').then((m) => m.Practicantes), title: 'Practicantes · Prácticas UNTELS' },
  { path: 'horas', loadComponent: () => import('./estudiante/horas').then((m) => m.Horas), title: 'Horas · Prácticas UNTELS' },
  { path: 'docente/supervision', loadComponent: () => import('./docente/supervision').then((m) => m.Supervision), title: 'Supervisión · Prácticas UNTELS' },
  { path: 'reuniones', loadComponent: () => import('./comision/reuniones').then((m) => m.Reuniones), title: 'Reuniones · Prácticas UNTELS' },
  { path: 'director/incidencias', loadComponent: () => import('./director/incidencias').then((m) => m.Incidencias), title: 'Incidencias · Prácticas UNTELS' },
  { path: 'cierres', loadComponent: () => import('./comision/cierres').then((m) => m.Cierres), title: 'Dictámenes y constancias · Prácticas UNTELS' },
  { path: 'director/ampliaciones', loadComponent: () => import('./director/ampliaciones').then((m) => m.Ampliaciones), title: 'Ampliaciones · Prácticas UNTELS' },
  { path: '**', loadComponent: () => import('./pendiente').then((m) => m.Pendiente) },
];
