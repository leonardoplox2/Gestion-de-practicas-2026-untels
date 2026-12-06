# Plan de implementación: MVP del Sistema de Gestión de Prácticas UNTELS

## Resumen

Construir para el **viernes 11 de diciembre de 2026** el flujo principal de prácticas de punta a punta (solicitud → carta F-01 → entidad y convenio → práctica en curso → horas y monitoreo → informe → evaluación → dictamen → constancia), con la arquitectura híbrida aprobada: gateway + Keycloak + 3 microservicios en N-capas + Angular. Alcance exacto en [`docs/SPEC.md`](../docs/SPEC.md#alcance-de-la-entrega-del-viernes-mvp).

El trabajo se corta en **rebanadas verticales**: cada tarea entrega API + base + pantalla de un paso del flujo y deja el sistema funcionando. Las tareas están en [`todo.md`](todo.md).

## Decisiones de arquitectura

- **3 servicios en el MVP:** `estudiantes`, `practicas` (incluye entidades y convenios) y `documentos`, detrás de `gateway`. Se registra en ADR 0002.
- **REST síncrono** entre servicios (E2). `estudiantes` y `practicas` llaman a `documentos` para generar PDF; `practicas` consulta a `estudiantes` que la carta esté emitida.
- **Un PostgreSQL con 3 bases** (`sgpp_estudiantes`, `sgpp_practicas`, `sgpp_documentos`) en Docker: cumple "una base por servicio" sin 3 contenedores.
- **Keycloak con realm importado** desde JSON: roles `ESTUDIANTE`, `DIRECTOR`, `COMISION`, `PRESIDENTE_COMISION`, `SUPERVISOR`, `ENTIDAD`, `ADMIN` y un usuario de demo por rol.
- **Contratos de API (Paso 3 de la hoja de ruta):** cada servicio expone OpenAPI con springdoc; se exporta a `docs/api/` al cerrar cada rebanada. No se escribe OpenAPI a mano antes del código, por plazo.
- **Plazos configurables** en `application.yml` (141 créditos, 6.º ciclo, 6 h/día, 30 h/sem, 300 h, 30 días, 7 días hábiles). Para la demo, el plazo de 30 días se puede bajar a minutos.
- **Historial de estados:** cada cambio de estado de solicitud o práctica guarda fecha, usuario y motivo (base de CU-33).

## Requisitos en tu computadora (antes del lunes)

- JDK 25 (Eclipse Temurin), Docker Desktop con WSL 2, Node.js LTS y Angular CLI 22 (`npm i -g @angular/cli@22`).
- Verificar: `java -version`, `docker compose version`, `node -v`, `ng version`.

## Fases y calendario

| Día | Fase | Tareas |
|---|---|---|
| Lun 7 | 1. Fundación (Paso 4 de la hoja de ruta) | T1 a T5 |
| Mar 8 | 2. Solicitud y carta | T6 a T9 |
| Mié 9 | 3. Formalización y desarrollo | T10 a T13 |
| Jue 10 | 4. Cierre de la práctica | T14 a T19 |
| Vie 11 | 5. Entrega | T20 a T22 |

Cada fase termina en un **checkpoint** que tú verificas en tu computadora antes de seguir.

## Uso de skills (para cuidar tokens)

| Momento | Skill | Por qué |
|---|---|---|
| Cada tarea | `incremental-implementation` + `test-driven-development` | Avanzar en pasos pequeños con pruebas |
| Cada tarea | `ponytail` | Código mínimo, menos tokens |
| T5, T6 | `frontend-ui-engineering` | Solo al crear la base del frontend y el primer patrón de pantalla; las demás pantallas lo copian |
| T4 | `ci-cd-and-automation` | Una vez, para la CI |
| T21 | `code-review` (nivel medio) + `security-review` | Una sola revisión al final, no por tarea |
| — | Orquestadores / `/ship` | No se usan en el MVP: el costo no se justifica para una prueba de 5 días |

## Riesgos y mitigaciones

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Spring Cloud Gateway sin versión compatible con Spring Boot 4.1 | Alto | En T2 se verifica el release train; si no hay, se fija Spring Boot 4.0.x en todo el proyecto con un ADR |
| Configurar Keycloak consume el día 1 | Alto | Realm en JSON importado al arrancar; usuarios de demo listos |
| Docker Desktop lento o sin WSL 2 en Windows | Medio | Verificar requisitos el domingo; servicios Java se pueden correr fuera de Docker con `./mvnw spring-boot:run` |
| Una sola persona y 22 tareas | Alto | Rebanadas verticales: si el jueves no alcanza, se recorta T18–T19 y se entrega el flujo hasta la constancia |
| Librería de Keycloak para Angular 22 | Medio | Si no hay versión compatible, login OIDC con `angular-oauth2-oidc` o flujo manual de código |

## Preguntas abiertas

Ninguna por ahora.
