# ADR 0005: Notificaciones como microservicio propio

- Estado: Aceptada
- Fecha: 2026-12-10
- Modifica: [ADR 0004](0004-modulos-dentro-de-practicas.md) (solo para notificaciones)

## Contexto

El ADR 0004 dejó las notificaciones (CU-34) como módulo de `practicas` y las señaló como el primer candidato a extraer. Las notificaciones son un contexto distinto: no cambian el estado de la práctica, solo informan, y todos los módulos las producen. Además, la bandeja es lo que más se consulta (la campana de cada usuario pregunta cada 60 s), así que conviene que esa carga no recaiga en el servicio del trámite.

## Decisión

Crear el microservicio **`notificaciones`** (puerto 8083, base propia `sgpp_notificaciones`, cuatro capas):

- `GET /api/notificaciones` y `POST /api/notificaciones/lectura`: la bandeja del usuario, por el gateway. Incluye los avisos a su usuario y a sus roles (`rol:X`), leídos del token.
- `POST /api/notificaciones`: recibe avisos. Solo lo puede llamar la cuenta de servicio `sgpp-backend` (rol de realm `SERVICIO`), con un token *client_credentials* de Keycloak.

En `practicas`, el puerto de dominio `Notificador` no cambia; su adaptador pasa a ser `ClienteNotificaciones`, que:

- resuelve `ruc:X` a las cuentas de los representantes de la entidad (ese dato es de `practicas`);
- envía el aviso **después de confirmar la transacción**, para no avisar de algo que se revirtió;
- si `notificaciones` no responde, registra `NOTIFICACION_NO_ENTREGADA` en el log y el trámite continúa.

Las tablas `notificacion` y `notificacion_lectura` salen de `sgpp_practicas` (migración V18).

## Consecuencias

- La disponibilidad del trámite no depende de las notificaciones: si `notificaciones` cae, la campana deja de actualizarse pero solicitudes, informes y cierres siguen funcionando (probado apagando el contenedor).
- Cada servicio escala por separado; la campana ya no consulta la base de `practicas`.
- Un aviso enviado mientras `notificaciones` está caído se pierde. Si eso llegara a importar, el siguiente paso es una tabla *outbox* en `practicas` o una cola (RabbitMQ) entre ambos.
- Enviar avisos por correo (Mailpit en desarrollo) queda como trabajo futuro y se haría solo en este servicio.
- `reportes` sigue dentro de `practicas`: lee datos del mismo agregado y separarlo obligaría a copiar esos datos.
