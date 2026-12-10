# Tareas del MVP (replanificado el 2026-12-07)

Cada tarea: una rama `feature/Txx-...` y un PR a `main`. Verificación base de toda tarea: `./mvnw verify` en los servicios tocados y `npm test -- --watch=false` si se tocó el frontend.

## Fase 1: Fundación (martes 8)

- [x] **T1. Infraestructura local** · M
  - Aceptación: `docker compose -f infra/docker-compose.yml up -d` levanta PostgreSQL (2 bases) y Keycloak con el realm `sgpp`, 5 roles y un usuario de demo por rol; `.env.example` con `GEMINI_API_KEY` vacía.
  - Verificar: obtener un token por `curl` con `estudiante.demo` y ver su rol en el JWT.
- [x] **T2. API Gateway** · S · depende de T1
  - Aceptación: rutas `/api/practicas/**` y `/api/documentos/**`; 401 sin token; versión de Spring Cloud compatible verificada.
  - Verificar: prueba de integración; `curl` sin token da 401.
- [x] **T3. Esqueleto de `practicas`** · M · depende de T1
  - Aceptación: 4 capas, Flyway, resource server JWT con roles de Keycloak, datos de demo (estudiantes, prácticas concluidas, docentes), `GET /api/practicas/yo`.
  - Verificar: 200 con rol `ESTUDIANTE`, 403 con otro rol.
- [x] **T4. Integración continua** · S · depende de T3
  - Aceptación: GitHub Actions corre `./mvnw verify` y las pruebas del frontend en cada PR.
- [x] **T5. Base del frontend Angular** · M · depende de T2
  - Aceptación: login con Keycloak y menú según rol a través del gateway.
  - Verificar: `estudiante.demo` y `presidente.demo` ven menús distintos.

### Checkpoint 1
- [ ] Todo levanta con Docker; login en Angular; CI en verde.

## Fase 2: Presentación, asignación e IA (miércoles 9)

- [x] **T6. Presentar informe con declaración jurada (CU-23, CU-39)** · M · depende de T3, T5
  - Aceptación: el estudiante sube el informe F-06 (PDF) y la declaración jurada; se crea el expediente y queda POR_ASIGNAR en la bandeja del Presidente.
- [x] **T7. Asignar docente revisor (CU-40)** · S · depende de T6
  - Aceptación: el Presidente ve su bandeja y asigna un docente (A6); estado EN_REVISION.
- [x] **T8. Preevaluación con IA (CU-41, CU-44)** · M · depende de T7
  - Aceptación: al asignar, `practicas` llama al puerto `EvaluadorInforme`; el adaptador Gemini envía el PDF y el banco de observaciones y recibe JSON por criterio (conforme u observado + texto); sin clave usa el simulado; se guarda como borrador con origen IA.
  - Verificar: pruebas con el simulado; una llamada real manual con clave.
- [x] **T9. Ver borrador de la IA** · S · depende de T8
  - Aceptación: el docente ve su bandeja y el borrador por criterio.

### Checkpoint 2
- [ ] Un informe subido llega al docente con el borrador de la IA.

## Fase 3: Revisión del docente, aprobación y entrega (jueves 10)

- [x] **T10. Revisar observaciones (CU-42)** · M · depende de T9
  - Aceptación: el docente confirma, modifica, agrega o elimina cada observación; se guarda quién cambió qué frente a lo que propuso la IA.
- [x] **T11. Memorándum en PDF y vista previa (CU-13)** · M · depende de T10
  - Aceptación: `documentos` genera el PDF con la plantilla de `plantilla-informe-evaluacion.md`; el docente lo previsualiza y lo envía al Presidente.
- [x] **T12. Aprobar o devolver (CU-43)** · S · depende de T11
  - Aceptación: el Presidente aprueba o devuelve al docente con comentario.
- [x] **T13. Entrega por Secretaría (CU-43)** · S · depende de T12
  - Aceptación: Secretaría marca la entrega; el estudiante ve y descarga el memorándum; estado OBSERVADO o CONFORME.
- [x] **T14. Reevaluación de un informe observado** · S · depende de T13
  - Aceptación: el estudiante sube una nueva versión y el flujo vuelve a T8 conservando el historial.

### Checkpoint 3
- [x] Flujo completo de punta a punta, incluida una vuelta de corrección.

## Fase 4: Entrega (viernes 11)

- [x] **T15. Demo y colección Postman** · S
  - Aceptación: informes de ejemplo (uno conforme, uno con observaciones), colección Postman del flujo y README con cómo ejecutar.
- [x] **T16. Revisión de código y seguridad** · S
  - Aceptación: `code-review` medio y `security-review` sin hallazgos críticos abiertos; OpenAPI exportado a `docs/api/`.
- [x] **T17. Versión de entrega** · XS
  - Aceptación: `main` integrado, tag `v1.0-mvp` y guion de demo en `docs/demo.md`.

### Checkpoint final
- [ ] Criterios de éxito del MVP en `docs/SPEC.md` cumplidos.

## Fase 5: Sistema completo (10-dic)

- [x] **M1. Solicitud y carta de presentación** (CU-01 a CU-07) · PR #4
- [x] **M2. Plaza y formalización** (CU-08 a CU-12, CU-14, CU-15) · PR #5
- [x] **M3. Desarrollo y supervisión** (CU-16 a CU-22) · PR #6
- [x] **M4. Cierre de la práctica** (CU-24, CU-25, CU-28 a CU-31) · PR #7
- [x] **M5. Servicios comunes** (CU-34 a CU-38, CU-44) · PR #8
- [ ] Etiqueta `v1.1-sistema-completo` sobre `main` (crearla desde la PC: el proxy de la nube bloquea etiquetas).

