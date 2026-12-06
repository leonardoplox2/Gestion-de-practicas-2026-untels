# Spec: Sistema de Gestión de Prácticas Preprofesionales UNTELS 2026

Estado: **aprobada** (supuestos E1–E7 aprobados el 2026-12-06). Entrega de la prueba: **viernes 11 de diciembre de 2026**. Desarrollo a cargo de una sola persona.

## Supuestos de esta especificación

Corregir aquí antes de aprobar; si nadie los cambia, se toman como válidos.

| N.º | Supuesto |
|---|---|
| E1 | Cada microservicio usa **Maven** (con `mvnw`) y el paquete base `pe.edu.untels.sgpp.<servicio>`. |
| E2 | En la versión 1 los servicios se comunican solo por **REST síncrono**. Los eventos con un broker (RabbitMQ) se evaluarán en un ADR posterior. |
| E3 | Keycloak emite tokens JWT; el gateway los valida y cada servicio vuelve a validar el rol. |
| E4 | Los PDF se guardan en disco local montado por Docker en la versión 1; MinIO llega después. |
| E5 | En desarrollo los correos se capturan con Mailpit (no se envían a nadie). |
| E6 | No hay integración real con el sistema académico en la versión 1: el estudiante sube su récord y el Director lo valida (A2, variante manual). Se deja una interfaz para conectarlo luego. |
| E7 | El sistema se entrega como demo local con Docker Compose; no hay despliegue a un servidor de la UNTELS. |

## Alcance de la entrega del viernes (MVP)

Por plazo (5 días) y equipo (1 persona), la entrega cubre el **flujo principal de punta a punta** y demuestra la arquitectura híbrida con 3 microservicios. El resto del mapa queda especificado para la versión 2.

| Servicio MVP | Casos de uso |
|---|---|
| `plataforma` (gateway + Keycloak con usuarios de demo por rol) | CU-32, CU-36 (realm precargado) |
| `estudiantes` | CU-01, CU-02, CU-03 (récord manual), CU-04, CU-05, CU-06 |
| `practicas` (incluye entidades y convenios en el MVP) | CU-08, CU-11, CU-12, CU-14, CU-15, CU-16, CU-17, CU-18, CU-22, CU-23, CU-26, CU-27, CU-29, CU-30, CU-31, CU-33 |
| `documentos` | CU-13: PDF de carta F-01 y constancia de PPP |
| `frontend` | Una pantalla por paso del flujo, según rol |

**Quedan para la v2:** CU-07, CU-09, CU-10, CU-19, CU-20, CU-21, CU-24, CU-25, CU-28, CU-34, CU-35, CU-37 (en el MVP los parámetros viven en `application.yml`, siguen siendo configurables), CU-38, y los servicios `entidades-convenios` (separado), `notificaciones` y `reportes`.

**Ajustes del MVP a los criterios de éxito:** el criterio 2 aplica a los casos de uso del MVP; el 5 se limita a F-01 y la constancia; el 7 (carga con 100 usuarios) queda para la v2.

## Objetivo

Digitalizar el proceso de prácticas preprofesionales de la FIG según el RCO N.° 001-2020-UNTELS: desde la solicitud de la carta de presentación hasta la constancia final, con trazabilidad del expediente, control de plazos y documentos generados desde los formatos F-01 a F-06.

**Usuarios:** estudiantes del VII al X ciclo, Director de Escuela, Comisión de Prácticas (y su Presidente), docentes supervisores, entidades receptoras y un administrador técnico.

**Alcance funcional:** los 38 casos de uso de [`requisitos/casos-de-uso.md`](requisitos/casos-de-uso.md), con las reglas y supuestos de [`requisitos/normativa.md`](requisitos/normativa.md).

**Fuera de alcance (v1):** pagos y subvenciones, firma digital con validez legal, modificación del sistema académico institucional, app móvil nativa.

## Mapa de capacidades

Cada módulo tendrá su propia mini-spec (`docs/spec/SPEC-<id>.md`) al iniciar su desarrollo en el Paso 5. Los ids no cambian.

| Id | Responsabilidad | Casos de uso | Depende de |
|---|---|---|---|
| `plataforma` | Gateway, Keycloak (usuarios y roles), Docker Compose, CI | CU-32, CU-36 | — |
| `documentos` | Generar PDF desde F-01 a F-06 y guardar archivos | CU-13, CU-24 | plataforma |
| `estudiantes` | Datos del estudiante, solicitud y carta de presentación | CU-01 a CU-07 | plataforma, documentos |
| `entidades-convenios` | Entidades, verificación Art. 20, convenios y cartas de aceptación | CU-08, CU-11, CU-12 | plataforma, documentos, estudiantes |
| `practicas` | Ciclo de vida: ficha, supervisor, horas, monitoreo, incidencias, informe, evaluación, constancia, plazos y parámetros | CU-09, CU-10, CU-14 a CU-23, CU-25 a CU-31, CU-37, CU-38 | plataforma, documentos, estudiantes, entidades-convenios |
| `notificaciones` | Avisos por correo y en la app ante cambios de estado y plazos | CU-34 | plataforma (lo llaman los demás) |
| `reportes` | Consulta de expediente, reportes y auditoría | CU-33, CU-35 | estudiantes, entidades-convenios, practicas |
| `frontend` | Aplicación Angular por rol | Todas las pantallas | gateway |

**Orden de construcción:** plataforma → documentos → estudiantes → entidades-convenios → practicas → notificaciones → reportes. El frontend crece junto con cada módulo (cada módulo se entrega con sus pantallas), no al final.

## Stack

Java 25 LTS · Spring Boot 4.1 (Web, Security, Data JPA, Validation) · Flyway · springdoc-openapi · Spring Cloud Gateway · Keycloak · PostgreSQL (una base por servicio) · OpenHTMLtoPDF · Spring Mail · Angular 22 + TypeScript · JUnit 5 · Testcontainers · Docker Compose · GitHub Actions · VS Code.

## Comandos

```bash
# Infraestructura completa (bases, Keycloak, Mailpit, gateway, servicios)
docker compose -f infra/docker-compose.yml up -d
docker compose -f infra/docker-compose.yml down

# Un microservicio (desde services/<servicio>)
./mvnw spring-boot:run          # ejecutar
./mvnw test                     # pruebas unitarias
./mvnw verify                   # unitarias + integración (Testcontainers) + cobertura

# Frontend (desde frontend/)
npm ci
npm start                       # http://localhost:4200
npm test -- --watch=false
npm run lint
```

## Estructura del proyecto

```
services/<servicio>/
  src/main/java/pe/edu/untels/sgpp/<servicio>/
    presentacion/     controladores REST, DTO de entrada/salida
    aplicacion/       casos de uso (un servicio de aplicación por CU o grupo)
    dominio/          entidades, objetos de valor, reglas, puertos (interfaces)
    infraestructura/  JPA, archivos, clientes REST, configuración
  src/main/resources/db/migration/   migraciones Flyway
  src/test/java/...                  pruebas espejo de la estructura
gateway/              Spring Cloud Gateway
frontend/src/app/<modulo>/           pantallas por módulo y rol
infra/                docker-compose.yml, realm de Keycloak, scripts SQL iniciales
docs/                 spec, requisitos, ADR, contratos OpenAPI (docs/api/)
```

## Estilo de código

- Nombres de dominio en español (`Solicitud`, `emitirCarta`), términos técnicos del framework en inglés (`Controller`, `Repository`).
- El dominio no importa Spring ni JPA; la infraestructura implementa los puertos del dominio.
- Plazos y umbrales del reglamento se leen de parámetros (CU-37), nunca como números sueltos.

```java
package pe.edu.untels.sgpp.estudiantes.dominio;

public final class Solicitud {
    private EstadoSolicitud estado = EstadoSolicitud.SOLICITADA;

    public void observar(String motivo) {
        if (estado != EstadoSolicitud.SOLICITADA) {
            throw new ReglaNegocioException("Solo se observa una solicitud en estado SOLICITADA");
        }
        this.estado = EstadoSolicitud.OBSERVADA;
        this.observacion = motivo;
    }
}
```

- Commits en español e imperativo, citando el caso de uso: `Agrega observación de solicitud (CU-05)`.

## Estrategia de pruebas

| Nivel | Qué cubre | Herramienta | Ubicación |
|---|---|---|---|
| Unitarias | Reglas de dominio y casos de uso (plazos, umbrales, transiciones de estado) | JUnit 5 | `src/test/.../dominio`, `.../aplicacion` |
| Integración | Repositorios, migraciones y endpoints con base real | Spring Boot Test + Testcontainers | `src/test/.../infraestructura`, `.../presentacion` |
| Contrato | Respuestas conforme al OpenAPI de `docs/api/` | Pruebas de controlador | por servicio |
| Seguridad | Cada endpoint rechaza roles no autorizados (403) | Spring Security Test | por servicio |
| Frontend | Componentes y servicios | Pruebas de Angular | `frontend/src/**/*.spec.ts` |
| Extremo a extremo | Flujo completo de solicitud a constancia | Colección Postman | `docs/api/postman/` |

**Cobertura mínima:** 80 % en `dominio` y `aplicacion` de cada servicio.

## Límites

- **Siempre:** trabajar en una rama por tarea y entrar a `main` por PR; correr `./mvnw verify` o `npm test` antes de cada commit; validar entradas en `presentacion`; registrar en el expediente cada cambio de estado.
- **Preguntar antes:** agregar una dependencia nueva; cambiar el esquema de una base ya migrada; cambiar la CI; crear un microservicio que no esté en el mapa.
- **Nunca:** subir secretos o `.env`; hacer push directo a `main`; desactivar o borrar pruebas para que pasen; poner reglas del reglamento como constantes sueltas.

## Criterios de éxito (versión 1)

1. Con `docker compose up` se levanta todo y se puede recorrer el flujo completo de la página de flujo: solicitud → carta → convenio → práctica → informe → constancia.
2. Cada caso de uso CU-01 a CU-38 tiene al menos una prueba automatizada que pasa.
3. Las reglas de `normativa.md` (141 créditos, 48 h, 300 h, 6 h/día, 30 h/semana, 30 + 30 días, 7 días hábiles) se validan y se pueden cambiar desde la configuración sin tocar código.
4. Cada rol solo ve y hace lo que le corresponde; las pruebas de seguridad dan 403 a los demás.
5. Se generan los PDF F-01 a F-06 con los datos del expediente.
6. Al vencer un plazo (48 h, 30 días) el sistema avisa y, en el caso del Art. 30, marca la práctica como "Sin validez".
7. Consultar el estado de un expediente responde con p95 ≤ 2 s con 100 usuarios concurrentes (meta del Avance 3).
8. La revisión de seguridad final no deja hallazgos críticos abiertos.

## Preguntas resueltas

1. Fecha de entrega: viernes 11 de diciembre de 2026 (prueba del curso).
2. Sistema académico real: no hay acceso por ahora; se usa la variante manual (E6).
3. Equipo: una sola persona desarrolla todo el proyecto.
