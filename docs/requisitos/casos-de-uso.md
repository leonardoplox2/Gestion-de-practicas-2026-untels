# Casos de uso

Derivados del flujo de prácticas (RCO N.° 001-2020-UNTELS). Base: artículo del reglamento, disposición complementaria final (DCF), supuesto del flujo (S1–S9) o supuesto de diseño (A1–A8).


## Solicitud y carta de presentación

_Etapa 1 del flujo_

| ID | Caso de uso | Actores | Base | Resultado o estado |
|---|---|---|---|---|
| CU-01 | Solicitar carta de presentación | Estudiante | Art. 18 a, b | Solicitada |
| CU-02 | Subsanar solicitud observada | Estudiante | S2 | Solicitada |
| CU-03 | Verificar ciclo y créditos | Sistema académico | Art. 18 b · A2 | Valida 6.º ciclo o 141 créditos |
| CU-04 | Evaluar solicitud | Director de Escuela | Art. 18 | Aprobada u observada |
| CU-05 | Observar solicitud | (incluido o extensión) | S2 | Observada |
| CU-06 | Emitir carta de presentación (F-01) | Director de Escuela | Art. 18, F-01 | Carta emitida |
| CU-07 | Alertar vencimiento de 48 h | Temporizador | Art. 18 · S6 | Aviso al Director |

Relaciones: CU-01 «include» CU-03; CU-04 «include» CU-03; CU-05 «extend» CU-04.

## Plaza y formalización

_Etapa 2 del flujo_

| ID | Caso de uso | Actores | Base | Resultado o estado |
|---|---|---|---|---|
| CU-08 | Registrar entidad y plaza | Estudiante | Art. 19 | En postulación |
| CU-09 | Firmar carta de compromiso (F-03) | Estudiante | F-03 · S3 | Compromiso firmado |
| CU-10 | Solicitar validación de trabajo actual | Estudiante | Art. 28 | Solicitud de supervisor |
| CU-11 | Verificar requisitos de la entidad | Comisión de Prácticas | Art. 20 · S1 | Entidad apta o rechazada |
| CU-12 | Registrar convenio o carta de aceptación | Entidad receptora, Comisión de Prácticas | Art. 16, 22, 27 · F-02 | Formalizada |
| CU-13 | Generar documento desde formato | (incluido o extensión) | F-01 a F-06 | PDF con datos del expediente |
| CU-14 | Registrar ficha de práctica (F-04) | Comisión de Prácticas | F-04 · S3 | Ficha registrada |
| CU-15 | Asignar docente supervisor | Comisión de Prácticas, Director de Escuela | Art. 11, 12, 28 · S4 | En curso |

Relaciones: CU-12 «include» CU-13; CU-09 «include» CU-13; CU-14 «include» CU-13.

## Desarrollo y supervisión

_Etapa 3 del flujo_

| ID | Caso de uso | Actores | Base | Resultado o estado |
|---|---|---|---|---|
| CU-16 | Registrar horas y actividades | Estudiante | Art. 21 · A3 | Avance acumulado |
| CU-17 | Controlar jornada y mínimo de 300 h | (incluido o extensión) | Art. 21 | Alerta si excede 6 h/día o 30 h/sem |
| CU-18 | Registrar monitoreo | Docente supervisor | Art. 11, 23 | Seguimiento registrado |
| CU-19 | Convocar reunión de supervisores | Comisión de Prácticas | Art. 12, 23 | Reunión agendada |
| CU-20 | Reportar incidencia o abandono | Docente supervisor, Entidad receptora | Art. 24, 26 | Incidencia abierta |
| CU-21 | Registrar sanción | Director de Escuela | Art. 26 · 2.ª DCF | Anulada por sanción |
| CU-22 | Emitir certificado de prácticas (F-05) | Entidad receptora | Art. 22, F-05 | Concluida |

Relaciones: CU-16 «include» CU-17; CU-21 «extend» CU-20.

## Informe final y evaluación

_Etapa 4 del flujo_

| ID | Caso de uso | Actores | Base | Resultado o estado |
|---|---|---|---|---|
| CU-23 | Presentar informe final (F-06) con declaración jurada | Estudiante | Art. 29, 31, F-06 · A7 | Informe presentado |
| CU-24 | Adjuntar certificado de la entidad | (incluido o extensión) | Art. 29 | Certificado anexado |
| CU-25 | Solicitar ampliación de plazo | Estudiante | Art. 30 | Ampliación solicitada |
| CU-26 | Evaluar informe | Docente revisor, asistido por IA | Art. 29 · 7 días háb. · A5 | Conforme u observado |
| CU-27 | Observar informe | (incluido o extensión) | S5 | Informe observado |
| CU-28 | Resolver ampliación | Director de Escuela | Art. 30 | Ampliación de plazo |
| CU-29 | Emitir dictamen | Presidente de Comisión | Art. 10 | Conforme |
| CU-30 | Emitir constancia de PPP | Director de Escuela | Art. 10, 32 · S7 | Constancia emitida |
| CU-31 | Invalidar práctica por vencimiento | Temporizador | Art. 30 | Sin validez |
| CU-39 | Derivar informe al Presidente de Comisión | Sistema | A7 | En revisión de Comisión |
| CU-40 | Asignar docente revisor | Presidente de Comisión | Art. 10 · A6 | Revisor asignado |
| CU-41 | Generar preevaluación con IA | Módulo de IA | A5 | Borrador de informe de evaluación |
| CU-42 | Revisar observaciones de la IA | Docente revisor | A5 | Cada observación confirmada, modificada, agregada o eliminada |
| CU-43 | Aprobar y entregar informe de evaluación | Docente revisor, Presidente de Comisión, Secretaría | Art. 10 · A8 | Informe de evaluación entregado al estudiante |
| CU-44 | Mantener banco de observaciones y plantilla | Presidente de Comisión | A5 | Criterios vigentes |

Relaciones: CU-23 «include» CU-24; CU-23 «include» CU-39; CU-26 «include» CU-41; CU-26 «include» CU-42; CU-27 «extend» CU-26; CU-43 «include» CU-13.

Detalle del flujo de evaluación (lo explicó el profesor del curso): [`../arquitectura/flujo-evaluacion-informe.md`](../arquitectura/flujo-evaluacion-informe.md).

## Servicios comunes

_Transversal a todas las etapas_

| ID | Caso de uso | Actores | Base | Resultado o estado |
|---|---|---|---|---|
| CU-32 | Iniciar sesión | Usuario (cualquier rol) | A4 | Sesión con rol |
| CU-33 | Consultar expediente y estado | Usuario (cualquier rol) | 1.ª DCF | Solo lectura |
| CU-34 | Recibir notificaciones | Usuario (cualquier rol) | Art. 13, 25 | Aviso de cambio o plazo |
| CU-35 | Generar reportes | Director de Escuela, Comisión de Prácticas | Art. 12, 13 | Reporte por periodo |
| CU-36 | Gestionar usuarios y roles | Administrador | A4 | Cuentas y permisos |
| CU-37 | Configurar plazos y parámetros | Administrador | Art. 18, 21, 29, 30 | Reglas vigentes |
| CU-38 | Resolver caso no contemplado | Director de Escuela, Coordinador / VP Académico | 2.ª DCF | Resolución registrada |
