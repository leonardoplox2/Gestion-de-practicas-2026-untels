# ADR 0002: Preevaluación del informe final con la API de Gemini

- Estado: Aceptada
- Fecha: 2026-12-07 (revisada 2026-12-08: se cambia Claude por Gemini por costo)

## Contexto

El profesor del curso pidió que la propuesta vaya más allá de un sistema web tradicional. Hoy el docente toma el expediente y evalúa el informe final a mano. En el sistema propuesto, un módulo de IA prepara un borrador del informe de evaluación antes de que el docente empiece a revisar (CU-41). Para armarlo usa tres insumos:

- el reglamento,
- el banco de observaciones,
- la plantilla del memorándum.

Después, el docente confirma, modifica, agrega o elimina cada observación (CU-42). La IA acelera el trabajo, pero no reemplaza al docente: él tiene la última palabra.

El stack fijo (Java 25, Spring Boot 4.2 (ADR 0003), Angular 22, PostgreSQL, Keycloak) no incluye ningún servicio de IA, así que esta decisión lo amplía.

## Decisión

- Usar la **API de Gemini** (Google) en su **capa gratuita**, con el SDK Google Gen AI para Java (`com.google.genai:google-genai`). El modelo es configurable; por defecto `gemini-3.8-flash`. La versión exacta del SDK y el modelo se confirman en la documentación oficial al implementar T8.
- La preevaluación vive en el microservicio `practicas`, siguiendo las capas del ADR 0001:
  - `dominio`: el puerto `EvaluadorInforme` (recibe el texto del informe y el banco de observaciones, y devuelve una lista de observaciones por sección) y las entidades `InformeEvaluacion` y `Observacion`. Estas entidades guardan el origen de cada observación (IA o docente) y su estado (conforme u observado).
  - `infraestructura`: el adaptador `EvaluadorInformeGemini`, que llama a la API con salida estructurada (JSON validado contra un esquema), y el adaptador `EvaluadorInformeSimulado`, que devuelve observaciones fijas. El simulado se usa en las pruebas y cuando no hay clave configurada.
- El modelo, el nivel de razonamiento y el banco de observaciones son parámetros configurables (CU-37, CU-44), no constantes en el código.
- La clave se lee de la variable de entorno `GEMINI_API_KEY` (se crea gratis en Google AI Studio), que va en un `.env` ignorado por git. Nunca se sube al repositorio.
- Lo que devuelve la IA siempre se guarda como **borrador**. Solo pasa a definitivo cuando el docente lo aprueba (CU-43), y el expediente registra quién aprobó cada observación.

## Alternativas consideradas

- **API de Claude (Anthropic):** fue la primera opción, pero no tiene capa gratuita y el proyecto no tiene presupuesto. El puerto `EvaluadorInforme` permite volver a ella con solo otro adaptador.

- **Modelo local (por ejemplo, con Ollama):** no envía datos a terceros, pero pide una PC con más recursos y da resultados de menor calidad en español.
- **Solo reglas fijas (sin IA):** reglas como "la sección existe" o "hay anexos" son fáciles de programar, pero no evalúan el contenido y no cumplen el pedido de innovación del profesor.

## Consecuencias

- Agrega una dependencia nueva (`google-genai`). La capa gratuita no tiene costo, pero tiene límites de uso por minuto y por día (se ven en Google AI Studio); si se superan, la llamada falla y se usa el evaluador simulado.
- El texto del informe, que incluye datos del estudiante y de la entidad, se envía a Google. En la capa gratuita Google puede usar esos datos para mejorar sus productos y personas pueden revisarlos, así que en la demo del curso solo se usan informes de prueba, nunca informes reales. Antes de usarlo con datos reales, la Escuela debería aprobarlo.
- Sin internet o sin clave, el sistema sigue funcionando con el evaluador simulado.
- Las pruebas automáticas no llaman a la API real.
