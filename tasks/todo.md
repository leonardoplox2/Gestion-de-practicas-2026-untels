# Tareas del MVP

Cada tarea: una rama `feature/Txx-...` y un PR a `main`. Verificación base de toda tarea: `./mvnw verify` en los servicios tocados y `npm test -- --watch=false` si se tocó el frontend.

## Fase 1: Fundación (lunes 7)

- [ ] **T1. Infraestructura local** · M
  - Aceptación: `docker compose -f infra/docker-compose.yml up -d` levanta PostgreSQL (3 bases) y Keycloak con el realm `sgpp`, 7 roles y un usuario de demo por rol; ADR 0002 registra las decisiones del MVP.
  - Verificar: obtener un token por `curl` con el usuario `estudiante.demo` y ver su rol en el JWT.
  - Archivos: `infra/docker-compose.yml`, `infra/postgres/init.sql`, `infra/keycloak/realm-sgpp.json`, `docs/adr/0002-alcance-mvp.md`, `.env.example`.
- [ ] **T2. API Gateway** · S · depende de T1
  - Aceptación: rutas `/api/estudiantes/**`, `/api/practicas/**`, `/api/documentos/**`; rechaza sin token (401); versiones compatibles de Spring Cloud verificadas.
  - Verificar: prueba de integración del gateway; `curl` sin token da 401.
  - Archivos: `gateway/pom.xml`, `gateway/src/main/...`, `gateway/src/main/resources/application.yml`.
- [ ] **T3. Esqueleto del servicio `estudiantes`** · M · depende de T1
  - Aceptación: 4 capas creadas, Flyway con migración inicial, resource server JWT con roles de Keycloak, endpoint `GET /api/estudiantes/yo` que devuelve los datos del token; servirá de plantilla para los otros servicios.
  - Verificar: prueba que da 200 con rol `ESTUDIANTE` y 403 con otro rol.
  - Archivos: `services/estudiantes/**`.
- [ ] **T4. Integración continua** · S · depende de T3
  - Aceptación: GitHub Actions corre `./mvnw verify` de cada servicio y las pruebas del frontend en cada PR.
  - Verificar: el PR de T4 muestra los checks en verde.
  - Archivos: `.github/workflows/ci.yml`.
- [ ] **T5. Base del frontend Angular** · M · depende de T2
  - Aceptación: login con Keycloak, menú según rol, llamada a `/api/estudiantes/yo` a través del gateway.
  - Verificar: entrar con `estudiante.demo` y `director.demo` y ver menús distintos.
  - Archivos: `frontend/**` (proyecto nuevo).

### Checkpoint 1
- [ ] Todo levanta con Docker; login en Angular; gateway enruta con token; CI en verde.

## Fase 2: Solicitud y carta (martes 8)

- [ ] **T6. Solicitar carta (CU-01, CU-03)** · M · depende de T3, T5
  - Aceptación: el estudiante registra ciclo, créditos y sube su récord (PDF); se rechaza si no tiene 6.º ciclo ni ≥ 141 créditos (umbral en `application.yml`); queda en estado SOLICITADA con historial.
  - Verificar: pruebas de dominio del umbral; pantalla funcionando.
- [ ] **T7. Evaluar, observar y subsanar (CU-04, CU-05, CU-02)** · M · depende de T6
  - Aceptación: el Director ve la bandeja de solicitudes, aprueba u observa con motivo; el estudiante corrige y reenvía; transiciones inválidas dan error de negocio.
  - Verificar: pruebas de transiciones; recorrido en pantalla con dos usuarios.
- [ ] **T8. Servicio `documentos` (CU-13)** · M · depende de T3
  - Aceptación: `POST /api/documentos/carta-presentacion` genera el PDF F-01 desde plantilla HTML y lo guarda en disco; `GET` lo descarga; solo lo llaman roles autorizados.
  - Verificar: prueba que el PDF se genera con el nombre del estudiante.
- [ ] **T9. Emitir carta de presentación (CU-06)** · S · depende de T7, T8
  - Aceptación: el Director emite la carta de una solicitud aprobada; `estudiantes` llama a `documentos`; estado CARTA_EMITIDA; se registra si se cumplió el plazo de 48 h; el estudiante descarga su carta.
  - Verificar: prueba del flujo con `documentos` simulado; descarga en pantalla.

### Checkpoint 2
- [ ] Un estudiante obtiene su carta F-01 en PDF, pasando por una observación.

## Fase 3: Formalización y desarrollo (miércoles 9)

- [ ] **T10. Servicio `practicas` y registro de entidad (CU-08)** · M · depende de T9
  - Aceptación: el estudiante con carta emitida registra entidad (razón social, RUC, dirección, vacante) y plaza; `practicas` verifica la carta llamando a `estudiantes`; estado EN_POSTULACION.
  - Verificar: prueba que rechaza a quien no tiene carta.
- [ ] **T11. Verificar entidad y formalizar (CU-11, CU-12)** · M · depende de T10
  - Aceptación: la Comisión aprueba o rechaza la entidad según el Art. 20; el usuario Entidad registra la aceptación y se adjunta el convenio o la carta de aceptación; estado FORMALIZADA.
  - Verificar: pruebas de las tres condiciones del Art. 20; recorrido en pantalla.
- [ ] **T12. Ficha y supervisor (CU-14, CU-15)** · S · depende de T11
  - Aceptación: la Comisión registra fecha de inicio y horario (F-04) y asigna un docente supervisor; estado EN_CURSO.
  - Verificar: prueba de asignación; el supervisor ve la práctica en su bandeja.
- [ ] **T13. Horas y monitoreo (CU-16, CU-17, CU-18)** · M · depende de T12
  - Aceptación: el estudiante registra horas por día; se rechaza más de 6 h/día o 30 h/semana; se muestra el avance contra 300 h; el supervisor registra observaciones de monitoreo.
  - Verificar: pruebas de límites de jornada; barra de avance en pantalla.

### Checkpoint 3
- [ ] Una práctica pasa de entidad registrada a EN_CURSO y acumula horas con monitoreo.

## Fase 4: Cierre de la práctica (jueves 10)

- [ ] **T14. Certificado de la entidad (CU-22)** · S · depende de T13
  - Aceptación: la Entidad registra la fecha de fin y sube el certificado F-05; estado CONCLUIDA; empieza el plazo de 30 días.
  - Verificar: prueba que calcula la fecha límite.
- [ ] **T15. Presentar informe final (CU-23)** · S · depende de T14
  - Aceptación: el estudiante sube el informe F-06 dentro del plazo; fuera de plazo se rechaza; estado INFORME_PRESENTADO.
  - Verificar: pruebas dentro y fuera del plazo.
- [ ] **T16. Evaluar informe y dictamen (CU-26, CU-27, CU-29)** · M · depende de T15
  - Aceptación: la Comisión da conformidad u observa (el estudiante vuelve a subir); se muestra el vencimiento de 7 días hábiles; el Presidente emite el dictamen; estado CONFORME.
  - Verificar: pruebas de transiciones y cálculo de días hábiles.
- [ ] **T17. Emitir constancia (CU-30)** · S · depende de T16, T8
  - Aceptación: el Director emite la constancia de PPP en PDF vía `documentos`; estado CONSTANCIA_EMITIDA; el estudiante la descarga.
  - Verificar: prueba del flujo; descarga en pantalla.
- [ ] **T18. Invalidar por vencimiento (CU-31)** · S · depende de T14
  - Aceptación: una tarea programada marca SIN_VALIDEZ las prácticas sin informe tras el plazo; el plazo es configurable (minutos en el perfil de demo).
  - Verificar: prueba con reloj simulado.
- [ ] **T19. Consultar expediente (CU-33)** · S · depende de T17
  - Aceptación: cada rol ve el expediente que le corresponde con la línea de tiempo de estados y documentos.
  - Verificar: prueba de acceso por rol (403 a expedientes ajenos).

### Checkpoint 4
- [ ] Flujo completo de solicitud a constancia funcionando en local.

## Fase 5: Entrega (viernes 11)

- [ ] **T20. Datos de demo y colección Postman** · S
  - Aceptación: script de datos de demo; colección Postman que recorre el flujo completo; README con cómo ejecutar.
  - Verificar: la colección corre sin errores sobre un `docker compose up` limpio.
- [ ] **T21. Revisión de código y seguridad** · S
  - Aceptación: `code-review` medio y `security-review` sin hallazgos críticos abiertos; OpenAPI exportado a `docs/api/`.
  - Verificar: hallazgos corregidos o documentados.
- [ ] **T22. Versión de entrega** · XS
  - Aceptación: `main` con todo integrado, tag `v1.0-mvp` y guion de demo en `docs/demo.md`.
  - Verificar: demo ensayada de punta a punta.

### Checkpoint final
- [ ] Criterios de éxito del MVP en `docs/SPEC.md` cumplidos.
