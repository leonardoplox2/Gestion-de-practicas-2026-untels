# API Gateway

Punto de entrada único (puerto 8080). Valida el JWT de Keycloak (realm `sgpp`) y enruta:

| Ruta | Servicio | Variable |
|---|---|---|
| `/api/practicas/**` | `practicas` (8081) | `PRACTICAS_URL` |
| `/api/documentos/**` | `documentos` (8082) | `DOCUMENTOS_URL` |

Sin token responde 401. Los roles los valida cada servicio (SPEC E3).

```
cd gateway
./mvnw verify            # pruebas
./mvnw spring-boot:run   # requiere Keycloak levantado (infra/docker-compose.yml)
```
En Windows usa `mvnw.cmd`.
