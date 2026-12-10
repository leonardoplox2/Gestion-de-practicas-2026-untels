package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ObservacionTest {

    private final List<Criterio> criterios = List.of(
            new Criterio("OBS-01", "Estructura", "Tiene todas las secciones", "Faltan secciones"),
            new Criterio("OBS-09", "Resultados y evidencias", "Hay evidencias", "Faltan evidencias"));

    @Test
    void elBorradorTieneUnaObservacionPorCriterioEnOrdenYConOrigenIa() {
        var evaluacion = new Evaluacion("gemini-3.8-flash", List.of(
                new ResultadoCriterio("OBS-09", EstadoObservacion.OBSERVADO, "No hay capturas de los resultados"),
                new ResultadoCriterio("OBS-01", EstadoObservacion.CONFORME, "Tiene todas las secciones")));

        var borrador = Observacion.borradorDeIa(7L, criterios, evaluacion);

        assertThat(borrador).extracting(Observacion::numero).containsExactly(1, 2);
        assertThat(borrador).extracting(Observacion::codigoCriterio).containsExactly("OBS-01", "OBS-09");
        assertThat(borrador.get(1).estado()).isEqualTo(EstadoObservacion.OBSERVADO);
        assertThat(borrador.get(1).texto()).isEqualTo("No hay capturas de los resultados");
        assertThat(borrador).allSatisfy(o -> {
            assertThat(o.origen()).isEqualTo(OrigenObservacion.IA);
            assertThat(o.generadoPor()).isEqualTo("gemini-3.8-flash");
            assertThat(o.expedienteId()).isEqualTo(7L);
        });
    }

    @Test
    void unCriterioQueLaIaNoEvaluoQuedaObservadoParaRevisionManual() {
        var evaluacion = new Evaluacion("gemini-3.8-flash", List.of(
                new ResultadoCriterio("OBS-01", EstadoObservacion.CONFORME, "Completo"),
                new ResultadoCriterio("OBS-99", EstadoObservacion.CONFORME, "Criterio inventado")));

        var borrador = Observacion.borradorDeIa(7L, criterios, evaluacion);

        assertThat(borrador).hasSize(2);
        assertThat(borrador.get(1).estado()).isEqualTo(EstadoObservacion.OBSERVADO);
        assertThat(borrador.get(1).texto()).contains("no evaluó");
    }
}
