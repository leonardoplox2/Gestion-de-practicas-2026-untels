# ADR 0001: Arquitectura híbrida de microservicios con N-capas

- Estado: Aceptada
- Fecha: 2026-12-06

## Contexto

El sistema cubre 38 casos de uso en 5 módulos, con actores de varias áreas (estudiantes, Escuela, Comisión, docentes, entidades). El curso de Arquitectura de Software (Avance 3) propuso microservicios con API Gateway y una arquitectura N-capas orientada al dominio.

## Decisión

Usar microservicios moderados (pocos servicios, uno por subdominio) con API Gateway, identidad centralizada (Keycloak, OIDC) y una base de datos por servicio. Dentro de cada servicio, cuatro capas: presentación, aplicación, dominio e infraestructura. El dominio no depende de frameworks.

## Alternativas consideradas

- Monolito modular: más rápido de construir, pero se aleja del diseño evaluado en el curso.

## Consecuencias

- Más infraestructura desde el inicio (gateway, Keycloak, varias bases), que se resuelve con Docker Compose.
- Cada servicio se puede probar y desplegar por separado.
- La comunicación entre servicios debe definirse con contratos OpenAPI versionados (Paso 3).
