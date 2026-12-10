# Atributos de calidad: escenarios y evidencias

Escenarios medibles del Avance 3 (sección 4.2, Tabla 4) y cómo se cumplen en el sistema implementado. Medido el 10-dic-2026 con todo el sistema en Docker Compose (un contenedor por servicio).

| Atributo | Escenario | Mecanismo en el sistema | Evidencia | Resultado |
|---|---|---|---|---|
| **Rendimiento** | 100 usuarios concurrentes; p95 de respuesta ≤ 2 s | Servicios sin estado con JWT, consultas SQL indexadas, PDF en un servicio aparte | Prueba de carga k6 [`pruebas/carga/carga.js`](../../pruebas/carga/carga.js): 100 usuarios virtuales durante 1 min 45 s, 5 roles, 15 consultas distintas a través del gateway. Salida en [`resultado-carga-k6.txt`](resultado-carga-k6.txt) | **p95 = 12,7 ms**, 8 342 peticiones, 0 % de errores ✔ |
| **Seguridad** | Un usuario pide un documento de otra práctica → se deniega y se registra | Keycloak (OIDC, PKCE) y roles en cada endpoint (`@PreAuthorize`); verificación de propiedad del recurso; registro de cada 403 en la tabla `auditoria_acceso` y en el log (`ACCESO_DENEGADO`) | Prueba `ComunesControllerTest.unEstudianteQuePideElDocumentoDeOtraPracticaEsDenegadoYQuedaRegistrado`; pantalla *Auditoría de accesos* del Administrador | 403 y registro con usuario, roles, recurso y motivo ✔ |
| **Interoperabilidad** | Otro sistema consume la API documentada en JSON | API REST JSON con OpenAPI 3.1 generado por springdoc | [`docs/api/practicas.yaml`](../api/practicas.yaml) (83 operaciones) y [`docs/api/documentos.yaml`](../api/documentos.yaml); colección Postman en [`docs/demo/`](../demo/) | Contrato publicado ✔ |
| **Recuperabilidad** | Pérdida de datos: RPO ≤ 24 h, RTO ≤ 4 h | Respaldo diario con `pg_dump` (formato comprimido, 14 días de retención) y restauración con `pg_restore` | Scripts en [`infra/respaldo/`](../../infra/respaldo/) (`.ps1` para Windows, `.sh` para Linux). Simulacro: se borraron las 48 horas registradas de Diego, se restauró el respaldo y el servicio volvió a responder 200 | Restauración en **1 s** + ~30 s de arranque (RTO real < 1 min); RPO = 24 h con la tarea diaria ✔ |
| **Disponibilidad** | ≥ 99,5 % mensual | Contenedores con `restart: on-failure`, PostgreSQL con *healthcheck*, gateway como punto único de entrada, Keycloak separado de los servicios | Si un servicio cae, Docker lo reinicia solo; el frontend sigue cargando y muestra el error del servicio | Mecanismo implementado; medirlo exige un monitor externo (por ejemplo, Uptime Kuma que consulte el gateway cada minuto) durante un mes — trabajo futuro |
| **Escalabilidad** | Crecer en usuarios sin rediseñar | Servicios sin sesión (JWT), base por servicio, PDF fuera del servicio de negocio | Con la carga de 100 usuarios el p95 queda dos órdenes de magnitud por debajo del límite | Margen amplio; para varias réplicas de `practicas` hay que coordinar el temporizador (ADR 0004) |
| **Mantenibilidad** | Cambiar una regla del reglamento sin tocar código; cambios seguros | Parámetros del reglamento en la base (CU-37); 4 capas por servicio con dominio sin Spring; ADR por decisión | 70 pruebas en `practicas` (dominio y API con Testcontainers), 5 en `documentos`, pruebas del frontend; CI en GitHub Actions en cada PR | El Administrador cambia plazos desde la pantalla; CI en verde ✔ |

## Cómo repetir las mediciones

```bash
# Rendimiento (con el sistema levantado)
docker run --rm -i --network host grafana/k6 run - < pruebas/carga/carga.js
# En Windows con Docker Desktop:
docker run --rm -i -e BASE=http://host.docker.internal:8080 -e KC=http://host.docker.internal:8180 grafana/k6 run - < pruebas/carga/carga.js

# Recuperabilidad
infra/respaldo/respaldar.sh                         # o .\infra\respaldo\respaldar.ps1
infra/respaldo/restaurar.sh respaldos/<archivo>.dump # o .\infra\respaldo\restaurar.ps1 respaldos\<archivo>.dump
```

> La prueba de carga se hizo en una sola máquina, con todos los servicios en contenedores; en producción, con red real y Gemini (la preevaluación con IA es asíncrona y no entra en el p95), los tiempos serán mayores, pero el margen frente a 2 s es grande.
