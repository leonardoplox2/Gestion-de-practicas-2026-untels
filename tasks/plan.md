# Plan de implementación: MVP del Sistema de Gestión de Prácticas UNTELS

## Resumen

Construir para el **viernes 11 de diciembre de 2026** la **revisión del informe final con IA** de punta a punta (el estudiante sube informe y declaración jurada → el Presidente asigna docente → la IA genera el borrador → el docente ajusta → el Presidente aprueba → Secretaría entrega), con la arquitectura híbrida aprobada: gateway + Keycloak + 2 microservicios en N-capas (`practicas` con la IA, `documentos`) + Angular. Replanificado el 2026-12-07 tras la explicación del profesor. Alcance exacto en [`docs/SPEC.md`](../docs/SPEC.md#alcance-de-la-entrega-del-viernes-mvp).

El trabajo se corta en **rebanadas verticales**: cada tarea entrega API + base + pantalla de un paso del flujo y deja el sistema funcionando. Las tareas están en [`todo.md`](todo.md).

## Decisiones de arquitectura

- **2 servicios en el MVP:** `practicas` (expediente, flujo de evaluación e IA, según ADR 0002) y `documentos` (PDF del memorándum), detrás de `gateway`.
- **REST síncrono** entre servicios (E2): `practicas` llama a `documentos` para generar el PDF.
- **Un PostgreSQL con 2 bases** (`sgpp_practicas`, `sgpp_documentos`) en Docker.
- **Keycloak con realm importado** desde JSON: roles `ESTUDIANTE`, `PRESIDENTE_COMISION`, `DOCENTE`, `SECRETARIA`, `ADMIN` y un usuario de demo por rol.
- **IA (ADR 0002):** puerto `EvaluadorInforme` en el dominio; adaptador `EvaluadorInformeGemini` (SDK Google Gen AI para Java, modelo configurable, por defecto `gemini-3.8-flash`, salida JSON) y `EvaluadorInformeSimulado` para pruebas y demo sin clave.
- **Contratos de API (Paso 3 de la hoja de ruta):** cada servicio expone OpenAPI con springdoc; se exporta a `docs/api/` al cerrar cada rebanada. No se escribe OpenAPI a mano antes del código, por plazo.
- **Plazos configurables** en `application.yml` (141 créditos, 6.º ciclo, 6 h/día, 30 h/sem, 300 h, 30 días, 7 días hábiles). Para la demo, el plazo de 30 días se puede bajar a minutos.
- **Historial de estados:** cada cambio de estado de solicitud o práctica guarda fecha, usuario y motivo (base de CU-33).

## Requisitos en tu computadora (listos el 2026-12-07)

- JDK 25 (Eclipse Temurin), Docker Desktop con WSL 2, Node.js LTS y Angular CLI 22 (`npm i -g @angular/cli@22`).
- Verificar: `java -version`, `docker compose version`, `node -v`, `ng version`.

## Fases y calendario

| Día | Fase | Tareas |
|---|---|---|
| Mar 8 | 1. Fundación | T1 a T5 |
| Mié 9 | 2. Presentación, asignación e IA | T6 a T9 |
| Jue 10 | 3. Revisión del docente, aprobación y entrega | T10 a T14 |
| Vie 11 | 4. Entrega | T15 a T17 |

Cada fase termina en un **checkpoint** que tú verificas en tu computadora antes de seguir.

## Uso de skills (para cuidar tokens)

| Momento | Skill | Por qué |
|---|---|---|
| Cada tarea | `incremental-implementation` + `test-driven-development` | Avanzar en pasos pequeños con pruebas |
| Cada tarea | `ponytail` | Código mínimo, menos tokens |
| T8 | `source-driven-development` | Integrar Gemini siguiendo la documentación oficial del SDK, sin adivinar la API |
| T5, T6 | `frontend-ui-engineering` | Solo al crear la base del frontend y el primer patrón de pantalla; las demás pantallas lo copian |
| T4 | `ci-cd-and-automation` | Una vez, para la CI |
| T16 | `code-review` (nivel medio) + `security-review` | Una sola revisión al final, no por tarea |
| — | Orquestadores / `/ship` | No se usan en el MVP: el costo no se justifica para una prueba de 5 días |

## Riesgos y mitigaciones

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Spring Cloud Gateway sin versión compatible con Spring Boot 4.1 | Alto | En T2 se verifica el release train; si no hay, se fija Spring Boot 4.0.x en todo el proyecto con un ADR |
| Configurar Keycloak consume el día 1 | Alto | Realm en JSON importado al arrancar; usuarios de demo listos |
| Docker Desktop lento o sin WSL 2 en Windows | Medio | Verificar requisitos el domingo; servicios Java se pueden correr fuera de Docker con `./mvnw spring-boot:run` |
| Una sola persona y 17 tareas en 4 días | Alto | Rebanadas verticales; si el jueves no alcanza, se recorta T14 (reevaluación) y el PDF se reemplaza por la vista previa HTML |
| Sin clave de API el día de la demo | Medio | Evaluador simulado con la misma forma de respuesta (ADR 0002) |
| Librería de Keycloak para Angular 22 | Medio | Si no hay versión compatible, login OIDC con `angular-oauth2-oidc` o flujo manual de código |

## Preguntas abiertas

Ninguna por ahora.
