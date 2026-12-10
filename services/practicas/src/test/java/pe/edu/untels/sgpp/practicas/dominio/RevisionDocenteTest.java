package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

/** CU-42: el docente tiene la última palabra y se conserva lo que propuso la IA. */
class RevisionDocenteTest {

    private final Observacion propuesta = Observacion.borradorDeIa(1L,
            List.of(new Criterio("OBS-09", "Resultados y evidencias", "Hay evidencias", "Faltan evidencias")),
            new Evaluacion("gemini-3.8-flash", List.of(
                    new ResultadoCriterio("OBS-09", EstadoObservacion.OBSERVADO, "Faltan capturas")))).getFirst();

    @Test
    void elBorradorEmpiezaPendienteYGuardaLaPropuestaDeLaIa() {
        assertThat(propuesta.decision()).isEqualTo(DecisionDocente.PENDIENTE);
        assertThat(propuesta.textoIa()).isEqualTo("Faltan capturas");
    }

    @Test
    void modificarCambiaLaObservacionPeroConservaLoQueDijoLaIa() {
        var modificada = propuesta.modificar(EstadoObservacion.CONFORME, "  Las evidencias están en el anexo A3. ");

        assertThat(modificada.decision()).isEqualTo(DecisionDocente.MODIFICADA);
        assertThat(modificada.estado()).isEqualTo(EstadoObservacion.CONFORME);
        assertThat(modificada.texto()).isEqualTo("Las evidencias están en el anexo A3.");
        assertThat(modificada.estadoIa()).isEqualTo(EstadoObservacion.OBSERVADO);
        assertThat(modificada.textoIa()).isEqualTo("Faltan capturas");
    }

    @Test
    void eliminarLaMarcaSinBorrarlaYYaNoSePuedeEditar() {
        var eliminada = propuesta.eliminar();

        assertThat(eliminada.vigente()).isFalse();
        assertThatThrownBy(eliminada::confirmar).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elDocentePuedeAgregarUnaObservacionPropia() {
        var agregada = Observacion.agregada(1L, 13, "Bibliografía", EstadoObservacion.OBSERVADO, "No usa formato APA");

        assertThat(agregada.origen()).isEqualTo(OrigenObservacion.DOCENTE);
        assertThat(agregada.decision()).isEqualTo(DecisionDocente.AGREGADA);
        assertThat(agregada.modificar(EstadoObservacion.OBSERVADO, "Usar APA 7").decision())
                .isEqualTo(DecisionDocente.AGREGADA);
    }

    @Test
    void unaObservacionSinTextoNoSeAcepta() {
        assertThatThrownBy(() -> propuesta.modificar(EstadoObservacion.OBSERVADO, " "))
                .isInstanceOf(ReglaNegocioException.class);
    }
}
