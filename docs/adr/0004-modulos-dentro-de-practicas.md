# ADR 0004: Los casos de uso del proceso completo viven como módulos del servicio practicas

- Estado: Aceptada
- Fecha: 2026-12-10

## Contexto

El MVP (v1.0-mvp) implementó el flujo del informe final con IA. Después se pidió el sistema completo: 31 casos de uso más (solicitud, formalización, desarrollo, cierre y servicios comunes). El ADR 0001 dibuja servicios separados para estudiantes, entidades, notificaciones y reportes, pero todos comparten el mismo agregado (la práctica y su estado) y el plazo de entrega era de un día.

## Decisión

Implementar los 31 casos de uso **dentro del microservicio `practicas`**, como módulos con sus propios casos de uso de aplicación (`GestionarSolicitud`, `GestionarFormalizacion`, `GestionarDesarrollo`, `GestionarCierre`, servicios comunes), sus puertos de dominio y sus adaptadores, respetando las cuatro capas. `documentos` sigue siendo el servicio que genera todos los PDF (formatos F-01, F-03, F-04, F-05, dictamen y constancia con una plantilla genérica). La gestión de cuentas (CU-36) se delega a Keycloak por su API de administración.

Los repositorios nuevos usan `JdbcClient` (SQL explícito, un adaptador por puerto) junto a los repositorios JPA existentes.

## Alternativas consideradas

- **Un microservicio por módulo (ADR 0001 al pie de la letra):** cada cambio de estado de la práctica cruzaría servicios y necesitaría eventos y consistencia eventual; no cabía en el plazo y no aporta para un solo equipo.
- **Un servicio de notificaciones aparte:** hoy las notificaciones son filas en la base; el puerto `Notificador` permite moverlas a un servicio o a una cola sin tocar el dominio.

## Consecuencias

- Un solo despliegue y una sola base para el proceso; las transacciones son locales.
- Los límites siguen claros en el código (un caso de uso de aplicación, un controlador y un puerto por módulo), así que un módulo se puede extraer a su propio servicio cuando haga falta: `reportes` y `notificaciones` son los primeros candidatos.
- El temporizador (CU-07, CU-31) corre con `@Scheduled` dentro de `practicas`; con varias réplicas habría que coordinarlo (por ejemplo, ShedLock).
