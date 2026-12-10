# Contratos de la API (OpenAPI 3.1)

Exportados con springdoc desde los servicios en ejecución (`GET /v3/api-docs.yaml`, con token).

- [practicas.yaml](practicas.yaml): API pública de los 44 casos de uso (83 operaciones), a través del gateway (`http://localhost:8080`).
- [documentos.yaml](documentos.yaml): API interna; solo la usa `practicas`.

Para verlos, ábrelos en https://editor.swagger.io o en la extensión OpenAPI de VS Code. La colección Postman del flujo está en [`docs/demo/`](../demo/).
