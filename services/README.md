# Microservicios

Cada servicio es una aplicación Spring Boot con cuatro capas: `presentacion` (controladores REST), `aplicacion` (casos de uso), `dominio` (entidades y reglas, sin Spring ni JPA) e `infraestructura` (persistencia, integraciones).

| Servicio | Puerto | Responsabilidad | Casos de uso |
|---|---|---|---|
| `practicas` | 8081 | Ciclo de vida completo de la práctica, organizado en módulos: solicitud y carta, formalización, desarrollo y supervisión, informe final con IA, cierre y servicios comunes. Base propia `sgpp_practicas` | CU-01 a CU-31, CU-33, CU-35, CU-37 a CU-44 |
| `notificaciones` | 8083 | Bandeja de avisos de cada usuario y de sus roles; recibe los avisos que envía `practicas` con su cuenta de servicio. Base propia `sgpp_notificaciones` ([ADR 0005](../docs/adr/0005-microservicio-notificaciones.md)) | CU-34 |
| `documentos` | 8082 (solo red interna) | Genera todos los PDF (formatos F-01, F-03, F-04, F-05, memorándum, dictamen y constancia) | CU-13 y los PDF del resto |

Además, `gateway/` (Spring Cloud Gateway, 8080) es la entrada única, y Keycloak resuelve la identidad (CU-32) y las cuentas (CU-36, con su API de administración).

El diseño inicial (`docs/SPEC.md`) proponía también `estudiantes`, `entidades-convenios`, `notificaciones` y `reportes` como servicios aparte. Esos casos de uso comparten el mismo agregado (la práctica y su estado), así que se implementaron como módulos de `practicas`. La razón y cuándo convendría extraerlos está en el [ADR 0004](../docs/adr/0004-modulos-dentro-de-practicas.md). Después, `notificaciones` sí se extrajo a su propio servicio, porque no comparte ese agregado ([ADR 0005](../docs/adr/0005-microservicio-notificaciones.md)).
