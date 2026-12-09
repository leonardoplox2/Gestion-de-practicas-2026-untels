# ADR 0003: Spring Boot 4.2 con Spring Cloud 2026.0

- Estado: Aceptada
- Fecha: 2026-12-09

## Contexto

El stack fijaba Spring Boot 4.1. Al implementar el API Gateway (T2) se verificó que **ningún tren de Spring Cloud soporta Spring Boot 4.1**:

| Tren de Spring Cloud | Spring Boot |
|---|---|
| 2025.1 (Oakwood) | 4.0.x |
| 2026.0 (Paddington) | 4.2.x |

Fuentes: `spring-cloud-build` 5.0.5 se compila con Boot 4.0.10 y 5.1.0 con Boot 4.2.0 (Maven Central); [endoflife.date/spring-cloud](https://endoflife.date/spring-cloud).

## Decisión

Usar **Spring Boot 4.2.0** y **Spring Cloud 2026.0.0** en todo el proyecto (gateway y microservicios), en lugar de Spring Boot 4.1. Aún no había código en otros servicios, así que el cambio no cuesta nada.

## Alternativas consideradas

- **Bajar a Spring Boot 4.0.x con Spring Cloud 2025.1:** funciona, pero es una línea más antigua con soporte más corto.
- **Gateway en 4.2 y servicios en 4.1:** dos versiones de Spring en el mismo sistema, más difícil de mantener sin ninguna ventaja.

## Consecuencias

- El gateway usa `spring-cloud-starter-gateway-server-webflux` (Gateway 5.1) y las rutas van bajo `spring.cloud.gateway.server.webflux.routes`.
- Todos los servicios nuevos se crean con el padre `spring-boot-starter-parent` 4.2.0.
