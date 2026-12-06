# Microservicios

Cada servicio es una aplicación Spring Boot con su propia base PostgreSQL y cuatro capas: `presentacion` (controladores REST), `aplicacion` (casos de uso), `dominio` (entidades y reglas), `infraestructura` (JPA, archivos, integraciones).

| Servicio | Responsabilidad | Casos de uso |
|---|---|---|
| `estudiantes` | Datos del estudiante, ciclo y créditos, solicitud de carta | CU-01 a CU-07 |
| `entidades-convenios` | Entidades receptoras, verificación Art. 20, convenios y cartas de aceptación | CU-08, CU-11, CU-12 |
| `practicas` | Ciclo de vida de la práctica: ficha, supervisor, horas, monitoreo, incidencias, informe, evaluación, constancia, plazos | CU-09, CU-10, CU-14 a CU-31 |
| `documentos` | Generación de PDF desde los formatos F-01 a F-06 y almacenamiento de archivos | CU-13, CU-24 |
| `notificaciones` | Correos y avisos de cambio de estado y plazos | CU-34 |
| `reportes` | Reportes, consultas agregadas y auditoría | CU-35 |

La identidad (CU-32, CU-36) la resuelve Keycloak; la configuración de plazos (CU-37) vive en `practicas`. La asignación exacta se revisará en el Paso 3 (contratos de API).
