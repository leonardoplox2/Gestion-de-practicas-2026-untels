package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** CU-13: el docente envía el memorándum al Presidente solo cuando decidió cada propuesta. */
class EnvioMemorandumTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);
    private final Expediente enRevision = new Expediente(1L, 1L, "estudiante.demo", EstadoExpediente.EN_REVISION,
            HOY.minusDays(2), false, "docente.demo", null, null, null, null, null);

    private static Observacion propuesta(EstadoObservacion estado) {
        return Observacion.borradorDeIa(1L,
                List.of(new Criterio("OBS-09", "Resultados y evidencias", "Hay evidencias", "Faltan evidencias")),
                new Evaluacion("simulado", List.of(new ResultadoCriterio("OBS-09", estado, "texto")))).getFirst();
    }

    @Test
    void noSeEnviaConObservacionesPendientes() {
        assertThatThrownBy(() -> enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.CONFORME)), HOY))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("1 observaciones por revisar");
    }

    @Test
    void conUnaObservadaVigenteElResultadoEsObservado() {
        var enviado = enRevision.enviarAlPresidente(List.of(
                propuesta(EstadoObservacion.CONFORME).confirmar(),
                propuesta(EstadoObservacion.OBSERVADO).confirmar()), HOY);

        assertThat(enviado.estado()).isEqualTo(EstadoExpediente.EN_APROBACION);
        assertThat(enviado.resultado()).isEqualTo(EstadoObservacion.OBSERVADO);
        assertThat(enviado.fechaEnvio()).isEqualTo(HOY);
    }

    @Test
    void lasEliminadasNoCuentanParaElResultado() {
        var enviado = enRevision.enviarAlPresidente(List.of(
                propuesta(EstadoObservacion.CONFORME).confirmar(),
                propuesta(EstadoObservacion.OBSERVADO).eliminar()), HOY);

        assertThat(enviado.resultado()).isEqualTo(EstadoObservacion.CONFORME);
    }

    @Test
    void noSeEnviaDosVeces() {
        var enviado = enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.CONFORME).confirmar()), HOY);

        assertThatThrownBy(() -> enviado.enviarAlPresidente(List.of(), HOY)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elPresidenteApruebaYConservaElResultado() {
        var aprobado = enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.OBSERVADO).confirmar()), HOY)
                .aprobar();

        assertThat(aprobado.estado()).isEqualTo(EstadoExpediente.APROBADO);
        assertThat(aprobado.resultado()).isEqualTo(EstadoObservacion.OBSERVADO);
    }

    @Test
    void elPresidenteDevuelveConMotivoYVuelveARevision() {
        var enviado = enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.CONFORME).confirmar()), HOY);

        assertThatThrownBy(() -> enviado.devolver("  ")).isInstanceOf(ReglaNegocioException.class);
        var devuelto = enviado.devolver("Revisa de nuevo los anexos");
        assertThat(devuelto.estado()).isEqualTo(EstadoExpediente.EN_REVISION);
        assertThat(devuelto.comentarioDevolucion()).isEqualTo("Revisa de nuevo los anexos");
        assertThat(devuelto.resultado()).isNull();
        assertThatThrownBy(enRevision::aprobar).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void secretariaEntregaSoloLoAprobado() {
        var enviado = enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.CONFORME).confirmar()), HOY);

        assertThatThrownBy(() -> enviado.entregar(HOY)).isInstanceOf(ReglaNegocioException.class);
        var entregado = enviado.aprobar().entregar(HOY.plusDays(1));
        assertThat(entregado.estado()).isEqualTo(EstadoExpediente.ENTREGADO);
        assertThat(entregado.resultado()).isEqualTo(EstadoObservacion.CONFORME);
        assertThat(entregado.fechaEntrega()).isEqualTo(HOY.plusDays(1));
    }

    @Test
    void unInformeObservadoYEntregadoSeCorrigeEnUnExpedienteNuevoParaElMismoDocente() {
        var conforme = enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.CONFORME).confirmar()), HOY)
                .aprobar().entregar(HOY);
        var observado = enRevision.enviarAlPresidente(List.of(propuesta(EstadoObservacion.OBSERVADO).confirmar()), HOY)
                .aprobar().entregar(HOY);

        assertThatThrownBy(() -> conforme.corregir(HOY)).isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> enRevision.corregir(HOY)).isInstanceOf(ReglaNegocioException.class);
        var corregido = observado.corregir(HOY.plusDays(5));
        assertThat(corregido.id()).isNull();
        assertThat(corregido.expedienteAnteriorId()).isEqualTo(1L);
        assertThat(corregido.estado()).isEqualTo(EstadoExpediente.EN_REVISION);
        assertThat(corregido.docenteRevisor()).isEqualTo("docente.demo");
    }
}
