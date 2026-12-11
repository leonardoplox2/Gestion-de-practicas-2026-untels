# Sistema de Gestión de Prácticas Preprofesionales — UNTELS 2026

Sistema web para gestionar las prácticas preprofesionales de la Facultad de Ingeniería y Gestión de la UNTELS, desde la solicitud de la carta de presentación hasta la emisión de la constancia final, según el Reglamento de Prácticas Pre Profesionales (RCO N.° 001-2020-UNTELS).

## Arquitectura

Híbrida: **microservicios**, cada uno organizado internamente en **N-capas orientadas al dominio** (presentación, aplicación, dominio, infraestructura). Ver [ADR 0001](docs/adr/0001-arquitectura-hibrida.md). La evaluación del informe final se apoya en la API de Gemini (capa gratuita): ver [ADR 0002](docs/adr/0002-evaluacion-informe-con-ia.md). Microservicios: `practicas`, `documentos` y `notificaciones` ([ADR 0004](docs/adr/0004-modulos-dentro-de-practicas.md), [ADR 0005](docs/adr/0005-microservicio-notificaciones.md)).

```
Angular (frontend) ──► API Gateway ──► microservicios (REST/JSON, OpenAPI)
                          │                 │
                       Keycloak         PostgreSQL (una base por servicio)
                     (identidad, roles)  Almacenamiento de PDF (disco → MinIO)
```

## Stack

| Capa | Tecnología |
|---|---|
| Backend | Java 25 LTS, Spring Boot 4.2 + Spring Cloud 2026.0, Spring Security (JWT), Spring Data JPA, Flyway, springdoc-openapi |
| Gateway | Spring Cloud Gateway |
| Identidad | Keycloak (OIDC) |
| Frontend | Angular 22 + TypeScript |
| Base de datos | PostgreSQL (una por servicio) |
| Documentos PDF (F-01 a F-06) | Plantillas HTML + OpenHTMLtoPDF |
| IA (preevaluación del informe) | API de Gemini (capa gratuita) con el SDK Google Gen AI para Java |
| Plazos y alertas | Tareas programadas de Spring + Spring Mail |
| Pruebas | JUnit 5, Testcontainers, Postman |
| Infraestructura | Docker Compose, GitHub Actions |
| Editor | Visual Studio Code (ver `.vscode/extensions.json`) |

## Estructura

```
docs/
  requisitos/     flujo del proceso, casos de uso, reglas del reglamento
  adr/            decisiones de arquitectura
  arquitectura/   diagramas
services/         microservicios practicas, documentos y notificaciones (ver services/README.md)
gateway/          API Gateway
frontend/         aplicación Angular
infra/            Docker Compose, Keycloak, bases de datos
```

## Documentación de análisis

- [Reglas del reglamento y supuestos](docs/requisitos/normativa.md)
- [Casos de uso (44)](docs/requisitos/casos-de-uso.md)
- [Plantilla del informe de evaluación y banco de observaciones](docs/requisitos/plantilla-informe-evaluacion.md)
- [Diagrama del proceso general](docs/arquitectura/proceso-general.md)
- [Flujo de evaluación del informe con IA](docs/arquitectura/flujo-evaluacion-informe.md)
- [Especificación (SPEC)](docs/SPEC.md)
- [Guion de la demo, usuarios y colección Postman](docs/demo.md)
- [Contratos OpenAPI](docs/api/README.md)
- [Atributos de calidad: escenarios y evidencias (carga, seguridad, respaldo)](docs/calidad/atributos-de-calidad.md)

## Cómo ejecutar

Requisitos: Docker Desktop. Opcional: copia `.env.example` como `.env` y pon tu `GEMINI_API_KEY`; sin clave la IA usa el evaluador simulado.

**Todo el sistema con un comando** (PostgreSQL, Keycloak, `practicas`, `documentos`, `notificaciones`, `gateway` y el frontend):

```bash
docker compose -f infra/docker-compose.yml up -d --build
```

Abre http://localhost:4200. Usuarios demo (clave `demo`): `estudiante.demo`, `presidente.demo`, `docente.demo`, `secretaria.demo`, `admin.demo`. Para apagar: `docker compose -f infra/docker-compose.yml down` (agrega `-v` solo si quieres borrar los datos).

| Servicio | Puerto |
|---|---|
| Frontend (Nginx) | 4200 |
| Gateway | 8080 |
| practicas | 8081 (documentos no se publica: solo lo usa practicas por la red interna) |
| notificaciones | 8083 |
| Keycloak (consola admin/admin) | 8180 |
| PostgreSQL (usuario/clave `sgpp`) | 5433 |

**Para desarrollar** (recarga al instante y depuración en VS Code) levanta solo la base y Keycloak, y corre cada servicio aparte:

```bash
docker compose -f infra/docker-compose.yml up -d postgres keycloak
cd services/documentos && ./mvnw spring-boot:run   # igual en services/practicas, services/notificaciones y gateway
cd frontend && npm start
```

No mezcles los dos modos: los servicios en Docker y los locales usan los mismos puertos.

## Flujo de trabajo

- Una rama por tarea: `feature/CU-xx-descripcion`, `fix/...`, `docs/...`, `chore/...`.
- Todo cambio entra a `main` por Pull Request revisado por al menos un integrante.
- Mensajes de commit en español, en imperativo: `Agrega registro de solicitud (CU-01)`.
