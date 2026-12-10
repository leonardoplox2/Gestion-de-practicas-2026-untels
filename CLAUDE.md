# Instrucciones para Claude en este repositorio

- Idioma: español en código de dominio, documentación, commits y PR.
- Contexto de negocio: `docs/requisitos/normativa.md` y `docs/requisitos/casos-de-uso.md`. Cita el ID del caso de uso (CU-xx) en commits y PR.
- Arquitectura: microservicios en `services/`, cada uno con capas `presentacion`, `aplicacion`, `dominio`, `infraestructura`. El dominio no importa Spring ni JPA. Ver `docs/adr/`.
- Stack fijo: Java 25, Spring Boot 4.2 (ADR 0003), Angular 22, PostgreSQL, Keycloak, Docker Compose, API de Gemini con el SDK Google Gen AI para Java (ADR 0002). No cambiarlo sin un ADR nuevo.
- Reglas del reglamento (plazos, umbrales) van como parámetros configurables, no como números sueltos en el código.
- Una rama por tarea y PR hacia `main`. No hacer push directo a `main`.
- Mantener el código mínimo: no agregar dependencias ni abstracciones que ninguna tarea pida.
