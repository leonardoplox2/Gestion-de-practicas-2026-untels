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
| E8 | La preevaluación del informe final usa la API de Gemini (capa gratuita) desde el servicio `practicas`; sin clave se usa un evaluador simulado (ADR 0002). |

## Alcance de la entrega del viernes (MVP)

Actualizado el 2026-12-07 tras la explicación del profesor. El MVP se centra en lo que él evaluará como innovación: la **revisión del informe final con IA**, de punta a punta ([flujo](arquitectura/flujo-evaluacion-informe.md), [proceso actual y propuesto](procesos/proceso-actual-propuesto.html)).

| Servicio MVP | Casos de uso |
|---|---|
| `plataforma` (gateway + Keycloak; roles ESTUDIANTE, PRESIDENTE_COMISION, DOCENTE, SECRETARIA, ADMIN; un usuario de demo por rol) | CU-32, CU-36 (realm precargado) |
| `practicas` (expediente, informe con declaración jurada, asignación, preevaluación con IA, revisión del docente, aprobación y entrega) | CU-23, CU-39, CU-40, CU-41, CU-42, CU-43, CU-44 (banco precargado, solo lectura), CU-33 |
| `documentos` | CU-13: PDF del memorándum de evaluación |
| `frontend` | Pantallas de Estudiante, Presidente, Docente revisor y Secretaría |

**Datos de partida:** estudiantes, prácticas concluidas y docentes se cargan como datos de demo; las etapas previas (carta, convenio, horas) no se construyen en el MVP.

**Quedan para la v2:** el resto de casos de uso, la edición del banco desde la interfaz y los servicios `estudiantes`, `entidades-convenios`, `notificaciones` y `reportes`.

**Criterios de éxito del MVP:**
1. Con `docker compose up` se recorre el flujo propuesto: el estudiante sube informe y declaración jurada → el Presidente asigna docente → la IA genera el borrador → el docente ajusta → el Presidente aprueba → Secretaría entrega → el estudiante ve el memorándum.
2. La IA marca cada criterio del banco como conforme u observado; sin clave de API funciona el evaluador simulado.
3. Queda registrado qué propuso la IA y qué decidió el docente.
4. El memorándum se genera en PDF con los campos de la plantilla.
5. Cada rol solo ve y hace lo que le corresponde (pruebas de 403).
6. Un informe observado puede volver a presentarse y reevaluarse.

## Objetivo

Digitalizar el proceso de prácticas preprofesionales de la FIG según el RCO N.° 001-2020-UNTELS: desde la solicitud de la carta de presentación hasta la constancia final, con trazabilidad del expediente, control de plazos y documentos generados desde los formatos F-01 a F-06.

**Usuarios:** estudiantes del VII al X ciclo, Director de Escuela, Comisión de Prácticas (y su Presidente), docentes supervisores, entidades receptoras y un administrador técnico.

**Alcance funcional:** los 44 casos de uso de [`requisitos/casos-de-uso.md`](requisitos/casos-de-uso.md), con las reglas y supuestos de [`requisitos/normativa.md`](requisitos/normativa.md).

**Fuera de alcance (v1):** pagos y subvenciones, firma digital con validez legal, modificación del sistema académico institucional, app móvil nativa.

## Mapa de capacidades

Cada módulo tendrá su propia mini-spec (`docs/spec/SPEC-<id>.md`) al iniciar su desarrollo en el Paso 5. Los ids no cambian.

| Id | Responsabilidad | Casos de uso | Depende de |
|---|---|---|---|
| `plataforma` | Gateway, Keycloak (usuarios y roles), Docker Compose, CI | CU-32, CU-36 | — |
| `documentos` | Generar PDF desde F-01 a F-06 y guardar archivos | CU-13, CU-24 | plataforma |
| `estudiantes` | Datos del estudiante, solicitud y carta de presentación | CU-01 a CU-07 | plataforma, documentos |
| `entidades-convenios` | Entidades, verificación Art. 20, convenios y cartas de aceptación | CU-08, CU-11, CU-12 | plataforma, documentos, estudiantes |
| `practicas` | Ciclo de vida: ficha, supervisor, horas, monitoreo, incidencias, informe, evaluación con IA (preevaluación, revisión del docente, memorándum), constancia, plazos y parámetros | CU-09, CU-10, CU-14 a CU-23, CU-25 a CU-31, CU-37 a CU-44 | plataforma, documentos, estudiantes, entidades-convenios |
| `notificaciones` | Avisos por correo y en la app ante cambios de estado y plazos | CU-34 | plataforma (lo llaman los demás) |
| `reportes` | Consulta de expediente, reportes y auditoría | CU-33, CU-35 | estudiantes, entidades-convenios, practicas |
| `frontend` | Aplicación Angular por rol | Todas las pantallas | gateway |

> **Actualización (10-dic-2026):** `estudiantes`, `entidades-convenios`, `notificaciones` y `reportes` se implementaron como módulos dentro de `practicas`, no como servicios aparte (ver [ADR 0004](adr/0004-modulos-dentro-de-practicas.md)). Luego `notificaciones` pasó a ser un microservicio propio ([ADR 0005](adr/0005-microservicio-notificaciones.md)).

**Orden de construcción:** plataforma → documentos → estudiantes → entidades-convenios → practicas → notificaciones → reportes. El frontend crece junto con cada módulo (cada módulo se entrega con sus pantallas), no al final.

## Stack

Java 25 LTS · Spring Boot 4.2 (Web, Security, Data JPA, Validation) · Flyway · springdoc-openapi · Spring Cloud Gateway · Keycloak · PostgreSQL (una base por servicio) · OpenHTMLtoPDF · Spring Mail · SDK Google Gen AI para Java (API de Gemini, ADR 0002) · Angular 22 + TypeScript · JUnit 5 · Testcontainers · Docker Compose · GitHub Actions · VS Code.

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
2. Cada caso de uso CU-01 a CU-44 tiene al menos una prueba automatizada que pasa.
3. Las reglas de `normativa.md` (141 créditos, 48 h, 300 h, 6 h/día, 30 h/semana, 30 + 30 días, 7 días hábiles) se validan y se pueden cambiar desde la configuración sin tocar código.
4. Cada rol solo ve y hace lo que le corresponde; las pruebas de seguridad dan 403 a los demás.
5. Se generan los PDF F-01 a F-06 con los datos del expediente.
6. El docente recibe un borrador del informe de evaluación generado por la IA, puede confirmar, modificar, agregar o eliminar cada observación, y el memorándum aprobado llega al estudiante pasando por el Presidente y la Secretaría.
7. Al vencer un plazo (48 h, 30 días) el sistema avisa y, en el caso del Art. 30, marca la práctica como "Sin validez".
8. Consultar el estado de un expediente responde con p95 ≤ 2 s con 100 usuarios concurrentes (meta del Avance 3).
9. La revisión de seguridad final no deja hallazgos críticos abiertos.

## Preguntas resueltas

1. Fecha de entrega: viernes 11 de diciembre de 2026 (prueba del curso).
2. Sistema académico real: no hay acceso por ahora; se usa la variante manual (E6).
3. Equipo: una sola persona desarrolla todo el proyecto.
