# Guion de la demo · SGPP UNTELS

Demostración del flujo **propuesto** de revisión del informe final con IA (CU-23, CU-39 a CU-43, CU-26, CU-27, CU-13 y CU-33): el estudiante presenta el informe, el Presidente de la Comisión asigna un docente, la IA genera el borrador de observaciones, el docente lo revisa, el Presidente aprueba y Secretaría entrega el memorándum al estudiante.

> Principio: la IA acelera la revisión, pero no la reemplaza. Cada observación de la IA queda "pendiente" hasta que el docente la confirma, la modifica o la elimina, y el Presidente da la última palabra.

## Preparación (5 minutos antes)

1. Abre Docker Desktop.
2. En la raíz del repositorio, con una base limpia:
   ```bash
   docker compose -f infra/docker-compose.yml down -v
   docker compose -f infra/docker-compose.yml up -d --build
   ```
3. Opcional: pon `GEMINI_API_KEY` en `.env` para usar Gemini. Sin clave, el evaluador simulado marca siempre dos secciones como observadas, así que la demo funciona igual.
4. Abre http://localhost:4200. Para cambiar de rol, cierra sesión entre pasos o usa un navegador distinto por rol (las ventanas de incógnito comparten la sesión de Keycloak).

## Usuarios (clave `demo`)

| Usuario | Rol | Qué hace en la demo |
|---|---|---|
| `estudiante.demo` | Estudiante | Presenta el informe y la declaración jurada; descarga el memorándum |
| `presidente.demo` | Presidente de la Comisión | Asigna el docente revisor; aprueba o devuelve el memorándum |
| `docente.demo` | Docente revisor | Revisa el borrador de la IA y envía el memorándum |
| `secretaria.demo` | Secretaría | Entrega el memorándum aprobado al estudiante |
| `estudiante2.demo` | Estudiante (Bruno Quispe) | Escenario B: informe completo |
| `estudiante3.demo` | Estudiante (Carla Mendoza) | Escenario C: fuera de plazo, horas que no cuadran |
| `estudiante4.demo` | Estudiante (Diego Ramos) | Escenario D: práctica en curso |
| `docente2.demo` | Docente revisor (Marco Revisor) | Revisa los escenarios B y C |
| `admin.demo` | Administrador | Crea cuentas y cambia roles (Keycloak), ajusta los parámetros del reglamento |
| `director.demo` | Director de Escuela (Elena Directora) | Aprueba cartas, resuelve ampliaciones, incidencias y casos; emite la constancia; reportes |
| `comision.demo` | Comisión de Prácticas | Verifica entidades, formaliza, registra fichas, convoca reuniones |
| `entidad.demo` | Entidad receptora (Tienda Ejemplo, RUC 20601234567) | Carta de aceptación, incidencias y certificado F-05 de Diego |
| `coordinador.demo` | Coordinador académico | Resuelve casos no contemplados; reportes |
| `estudiante5.demo` | Estudiante (Fiorella Torres) | Escenario F: de la solicitud de carta a la práctica en curso |
| `estudiante6.demo` | Estudiante (Gabriel Soto) | Escenario G: no cumple el Art. 18 b (5 ciclos, 120 créditos) |
| `estudiante7.demo` | Estudiante (Hugo Paredes) | Escenario H: no presentó el informe a tiempo, la práctica queda sin validez |

Informes de ejemplo (ficticios) en [`docs/demo/ejemplos/`](demo/ejemplos/): `informe-conforme.pdf` (cumple el F-06), `informe-observado.pdf` (le faltan secciones, evidencias y anexos) y `declaracion-jurada.pdf`.

## Guion (unos 10 minutos)

| # | Rol | Acción | Qué decir |
|---|---|---|---|
| 1 | — | Mostrar el login | Login propio de la UNTELS sobre Keycloak (OIDC); cada usuario entra con su rol. |
| 2 | Estudiante | *Presentar informe final* → subir `informe-observado.pdf` y `declaracion-jurada.pdf` → Presentar | Pasos 1-2 del flujo: se crea el expediente en estado **Por asignar**. |
| 3 | Presidente | *Expedientes por asignar* → asignar a Diana Docente | Paso 4. Al asignar, el sistema dispara la revisión con IA (paso 5). |
| 4 | Docente | *Informes por revisar* → abrir el expediente | La IA revisó el informe contra el banco de observaciones del F-06 y dejó un borrador por sección (conforme/observado). |
| 5 | Docente | Confirmar una, modificar otra, agregar una nueva, eliminar una | Paso 6: el docente tiene la última palabra; se registra quién decidió cada observación. |
| 6 | Docente | *Vista previa del memorándum* → *Enviar memorándum al Presidente* | El PDF lo genera el microservicio `documentos`. |
| 7 | Presidente | *Memorándums por aprobar* → *Devolver al docente* con un comentario | Muestra el control: vuelve al docente con el motivo. |
| 8 | Docente | Ver el aviso de devolución → corregir → reenviar | |
| 9 | Presidente | *Aprobar* | Paso 7. |
| 10 | Secretaría | *Memorándums por entregar* → *Marcar como entregado* | Nuevo actor del flujo propuesto. |
| 11 | Estudiante | *Mi práctica* → *Descargar memorándum (PDF)* → *Presentar informe corregido* | Si salió observado, el estudiante corrige y el expediente nuevo vuelve al mismo docente y a la IA (CU-27). |

Cierre: comparar con el flujo actual (el docente revisa todo a mano) usando [`docs/procesos/proceso-actual-propuesto.html`](procesos/proceso-actual-propuesto.html).

## Escenarios adicionales

Datos ficticios listos en la base limpia (migración V10) y PDF en [`docs/demo/ejemplos/`](demo/ejemplos/). Sirven para mostrar que el sistema no sigue un solo camino feliz.

| Escenario | Estudiante | Qué subir | Qué muestra | Qué decir |
|---|---|---|---|---|
| **B. Informe completo** | `estudiante2.demo` | `informe-bruno-completo.pdf` + `declaracion-jurada-bruno.pdf` | Asignado a `docente2.demo`, la IA marca casi todo conforme; el docente confirma y el resultado sale CONFORME. | "La IA distingue un informe completo de uno incompleto; no observa por observar." |
| **C. Ampliación y horas que no cuadran** | `estudiante3.demo` | `informe-carla-horas-no-cuadran.pdf` + `declaracion-jurada-carla-sin-firma.pdf` | En *Mi práctica* Carla ve su plazo (Art. 29) y pide la única ampliación (Art. 30); el Director la aprueba en *Ampliaciones de plazo*. Luego presenta: la IA observa que las actividades suman 220 h y no 300, que faltan conclusiones y anexos, y que la declaración jurada no está firmada. | "Los plazos son parámetros configurables (CU-37), no números fijos. Y la IA cruza datos dentro del informe." |
| **D. Práctica en curso** | `estudiante4.demo` | Cualquier PDF | El sistema rechaza el informe: *Solo se presenta el informe final de una práctica concluida*. | "Las reglas del reglamento se validan en el dominio, no solo en la pantalla." |
| **E. Dos docentes** | `presidente.demo` | — | Al asignar, el Presidente elige entre Diana Docente y Marco Revisor; cada docente solo ve sus expedientes (otro docente recibe 403). | "Cada rol ve solo lo suyo; la seguridad está en el servidor." |

## Proceso completo (44 casos de uso)

Además del informe final, el sistema cubre todo el reglamento. Escenarios listos en la base limpia (migraciones V11 a V15):

| Escenario | Quién | Recorrido | Casos de uso |
|---|---|---|---|
| **F. De la solicitud a la práctica** | `estudiante5.demo` → `director.demo` → `estudiante5.demo` → `comision.demo` → `entidad.demo` → `comision.demo` | Fiorella revisa sus requisitos y solicita la carta; el Director la aprueba y se descarga la carta F-01; ella registra la plaza y firma el compromiso F-03; la Comisión declara apta a la entidad; la entidad sube la carta de aceptación; la Comisión registra la ficha F-04 y asigna supervisor: la práctica pasa a **En curso**. | CU-01 a CU-06, CU-08 a CU-12, CU-14, CU-15 |
| **G. No cumple requisitos** | `estudiante6.demo` | Gabriel intenta solicitar la carta y el sistema lo impide citando el Art. 18 b. | CU-01, CU-02 |
| **Diego: horas y certificado** | `estudiante4.demo` → `docente.demo` → `entidad.demo` → `director.demo` | Diego registra horas (máximo 6 por día y 30 por semana); al llegar a 300 se avisa a la entidad. El supervisor registra un monitoreo; la entidad reporta una incidencia y emite el certificado F-05 (práctica **Concluida**); el Director archiva o sanciona la incidencia. | CU-16 a CU-22 |
| **Bruno: dictamen y constancia** | `presidente.demo` → `director.demo` → `estudiante2.demo` | Tras el escenario B (informe CONFORME y entregado), el Presidente emite el dictamen y el Director la constancia; Bruno la descarga en PDF. | CU-25, CU-29, CU-30 |
| **H. Sin validez** | `estudiante7.demo` | Hugo terminó el 15/09 y no presentó informe: el temporizador marca la práctica **Sin validez** (al minuto de arrancar). | CU-31 |
| **Servicios comunes** | `admin.demo`, `presidente.demo`, `director.demo`, `coordinador.demo` | Campana de notificaciones en la cabecera; el Administrador crea una cuenta con clave temporal, restablece la clave olvidada de un usuario (y la lista se pagina de 30 en 30 con buscador) y cambia un parámetro; el Presidente agrega un criterio al banco de la IA; el Director registra un caso no contemplado y el Coordinador lo resuelve; *Reportes* del periodo con exportación a CSV. | CU-34 a CU-38, CU-44 |

> Si Keycloak ya estaba creado de una versión anterior, recréalo para que importe los usuarios y el cliente nuevos: `docker compose -f infra/docker-compose.yml up -d --force-recreate keycloak`.

Orden sugerido si hay poco tiempo: guion principal (escenario A, Ana) → D (10 segundos) → C (lo más llamativo de la IA) → B.

## Demo por API (Postman)

Importa [`docs/demo/sgpp.postman_collection.json`](demo/sgpp.postman_collection.json) en Postman y ejecuta las carpetas en orden (en el paso "Presentar informe" elige los PDF de ejemplo). También corre por consola, con la base limpia:

```bash
npx newman run docs/demo/sgpp.postman_collection.json --working-dir .
```

Recorre las 24 peticiones del flujo completo con 32 verificaciones, incluidas una petición sin token (401) y un estudiante que intenta asignar (403).

## Trabajo futuro

- Ingreso con el correo institucional (SSO de la UNTELS mediante Keycloak) y recuperación de contraseña por correo.
- Enviar los avisos también por correo desde el servicio `notificaciones`, y una cola u *outbox* para no perder avisos si ese servicio está caído (ver ADR 0005).
- Integración con el sistema académico real.
- Plazos del reglamento con alertas por correo (Art. 29: evaluación en 7 días hábiles).
- Gemini con plan de pago o modelo propio para usar informes reales (la capa gratuita no permite datos de estudiantes).
