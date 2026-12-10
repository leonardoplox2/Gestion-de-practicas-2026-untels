package pe.edu.untels.sgpp.practicas.infraestructura.ia;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import tools.jackson.databind.json.JsonMapper;

/** Sin llamar a la API: interpretación de la respuesta JSON y contenido del pedido. */
class EvaluadorInformeGeminiTest {

    private final EvaluadorInformeGemini evaluador =
            new EvaluadorInformeGemini(null, "gemini-3.8-flash", JsonMapper.builder().build());

    @Test
    void interpretaLaRespuestaJsonDeGemini() {
        var evaluacion = evaluador.interpretar("""
                {"resultados": [
                  {"codigo": "OBS-01", "estado": "CONFORME", "observacion": "Incluye las 11 secciones del F-06."},
                  {"codigo": "OBS-09", "estado": "OBSERVADO", "observacion": "Faltan capturas del sistema desarrollado."}
                ]}""");

        assertThat(evaluacion.generadoPor()).isEqualTo("gemini-3.8-flash");
        assertThat(evaluacion.resultados()).hasSize(2);
        assertThat(evaluacion.resultados().get(1).estado()).isEqualTo(EstadoObservacion.OBSERVADO);
    }

    @Test
    void siGeminiFallaUsaElSimuladoYLoRegistra() {
        // Cliente nulo: la llamada falla como fallaría sin red o al superar el límite gratuito.
        var pdf = new ArchivoPdf("x.pdf", "%PDF-1.4".getBytes(StandardCharsets.US_ASCII));
        var evaluacion = evaluador.evaluar(pdf, pdf, List.of(new Criterio("OBS-01", "Estructura", "c", "o")));

        assertThat(evaluacion.generadoPor()).isEqualTo("simulado (Gemini no disponible)");
        assertThat(evaluacion.resultados()).hasSize(1);
    }

    @Test
    void elPedidoIncluyeCadaCriterioDelBanco() {
        String lista = EvaluadorInformeGemini.listaDeCriterios(List.of(
                new Criterio("OBS-04", "Información general de la entidad", "Razón social, RUC", "Falta la razón social")));

        assertThat(lista).contains("OBS-04", "Razón social, RUC", "Información general de la entidad");
    }
}
