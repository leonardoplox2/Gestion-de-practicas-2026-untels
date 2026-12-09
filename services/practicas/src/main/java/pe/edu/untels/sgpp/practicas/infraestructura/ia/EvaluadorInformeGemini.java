package pe.edu.untels.sgpp.practicas.infraestructura.ia;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Part;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.Evaluacion;
import pe.edu.untels.sgpp.practicas.dominio.EvaluadorInforme;
import pe.edu.untels.sgpp.practicas.dominio.ResultadoCriterio;
import tools.jackson.databind.json.JsonMapper;

/**
 * Adaptador de Gemini (ADR 0002): envía el informe y la declaración jurada en PDF con el banco de
 * observaciones y pide una respuesta JSON validada por esquema. Si Gemini falla (sin red, límite de
 * la capa gratuita), usa el evaluador simulado y lo deja registrado en "generadoPor".
 */
public class EvaluadorInformeGemini implements EvaluadorInforme {

    private static final Logger log = LoggerFactory.getLogger(EvaluadorInformeGemini.class);

    static final String INSTRUCCIONES = """
            Eres asistente de la Comisión de Prácticas Preprofesionales de la Facultad de Ingeniería de la \
            UNTELS (Reglamento RCO 001-2020-UNTELS). Revisas el informe final de un estudiante, que debe \
            seguir la estructura del Formato 06, y su declaración jurada.
            Para CADA criterio de la lista decide si la sección está CONFORME u OBSERVADO:
            - OBSERVADO si la sección falta, está incompleta o no cumple el criterio. Escribe una observación \
            concreta y breve (máximo 2 oraciones) que diga qué falta o qué corregir y dónde.
            - CONFORME si cumple. Escribe en una oración qué evidencia del documento lo sustenta.
            Básate solo en el contenido de los PDF; no inventes datos. Si no puedes verificar un criterio \
            (por ejemplo, el formato tipográfico), márcalo OBSERVADO e indícalo. Escribe en español formal.
            Tu resultado es un borrador: un docente lo revisará y tendrá la última palabra.""";

    static final Map<String, Object> ESQUEMA = Map.of(
            "type", "object",
            "properties", Map.of("resultados", Map.of(
                    "type", "array",
                    "items", Map.of(
                            "type", "object",
                            "properties", Map.of(
                                    "codigo", Map.of("type", "string"),
                                    "estado", Map.of("type", "string", "enum", List.of("CONFORME", "OBSERVADO")),
                                    "observacion", Map.of("type", "string")),
                            "required", List.of("codigo", "estado", "observacion")))),
            "required", List.of("resultados"));

    record RespuestaIa(List<ResultadoIa> resultados) {
    }

    record ResultadoIa(String codigo, EstadoObservacion estado, String observacion) {
    }

    private final Client cliente;
    private final String modelo;
    private final JsonMapper json;

    public EvaluadorInformeGemini(Client cliente, String modelo, JsonMapper json) {
        this.cliente = cliente;
        this.modelo = modelo;
        this.json = json;
    }

    @Override
    public Evaluacion evaluar(ArchivoPdf informe, ArchivoPdf declaracionJurada, List<Criterio> criterios) {
        try {
            var config = GenerateContentConfig.builder()
                    .systemInstruction(Content.fromParts(Part.fromText(INSTRUCCIONES)))
                    .responseMimeType("application/json")
                    .responseJsonSchema(ESQUEMA)
                    .temperature(0.2f)
                    .build();
            var contenido = Content.fromParts(
                    Part.fromText("Informe final del estudiante:"),
                    Part.fromBytes(informe.contenido(), "application/pdf"),
                    Part.fromText("Declaración jurada:"),
                    Part.fromBytes(declaracionJurada.contenido(), "application/pdf"),
                    Part.fromText(listaDeCriterios(criterios)));
            return interpretar(cliente.models.generateContent(modelo, contenido, config).text());
        } catch (RuntimeException e) {
            log.warn("Gemini no respondió ({}); se usa el evaluador simulado", e.getMessage());
            return new EvaluadorInformeSimulado(EvaluadorInformeSimulado.NOMBRE + " (Gemini no disponible)")
                    .evaluar(informe, declaracionJurada, criterios);
        }
    }

    Evaluacion interpretar(String respuestaJson) {
        RespuestaIa respuesta = json.readValue(respuestaJson, RespuestaIa.class);
        return new Evaluacion(modelo, respuesta.resultados().stream()
                .map(r -> new ResultadoCriterio(r.codigo(), r.estado(), r.observacion()))
                .toList());
    }

    static String listaDeCriterios(List<Criterio> criterios) {
        return criterios.stream()
                .map(c -> "- %s | Sección: %s | Criterio de conformidad: %s | Observación tipo: %s"
                        .formatted(c.codigo(), c.seccion(), c.criterio(), c.observacionTipo()))
                .collect(Collectors.joining("\n", "Criterios del banco de observaciones:\n", ""));
    }
}
