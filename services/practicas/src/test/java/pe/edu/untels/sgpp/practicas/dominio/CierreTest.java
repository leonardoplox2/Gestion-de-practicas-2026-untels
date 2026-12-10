package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** CU-25, CU-28 a CU-31: ampliación, dictamen, constancia y vencimiento. */
class CierreTest {

    private static final LocalDate FIN = LocalDate.of(2026, 11, 12);
    private static final LocalDate LIMITE = FIN.plusDays(30);
    private static final Practica CONCLUIDA = new Practica(3L, "e", "Carla", "3", "X", FIN.minusMonths(4), FIN, 300,
            EstadoPractica.CONCLUIDA);

    private static Expediente expediente(EstadoExpediente estado, EstadoObservacion resultado) {
        return new Expediente(9L, 3L, "e", estado, FIN, false, "docente.demo", resultado, FIN, null, FIN, null);
    }

    @Test
    void laAmpliacionSePideDentroDelPlazoUnaSolaVezYSinInformePresentado() {
        assertThat(Ampliacion.solicitar(CONCLUIDA, false, false, LIMITE, LIMITE, "Enfermedad").estado())
                .isEqualTo(Ampliacion.Estado.PENDIENTE);
        assertThatThrownBy(() -> Ampliacion.solicitar(CONCLUIDA, false, false, LIMITE, LIMITE.plusDays(1), "x"))
                .hasMessageContaining("venció");
        assertThatThrownBy(() -> Ampliacion.solicitar(CONCLUIDA, false, true, LIMITE, FIN, "x")).hasMessageContaining("una sola");
        assertThatThrownBy(() -> Ampliacion.solicitar(CONCLUIDA, true, false, LIMITE, FIN, "x")).hasMessageContaining("Ya presentaste");
    }

    @Test
    void rechazarLaAmpliacionExigeMotivo() {
        var pendiente = Ampliacion.solicitar(CONCLUIDA, false, false, LIMITE, FIN, "Viaje");
        assertThatThrownBy(() -> pendiente.resolver(false, " ", FIN)).isInstanceOf(ReglaNegocioException.class);
        assertThat(pendiente.resolver(true, null, FIN).aprobada()).isTrue();
    }

    @Test
    void elDictamenExigeInformeConformeYEntregado() {
        assertThatThrownBy(() -> Cierre.dictaminar(expediente(EstadoExpediente.ENTREGADO, EstadoObservacion.OBSERVADO), FIN))
                .hasMessageContaining("conforme");
        assertThatThrownBy(() -> Cierre.dictaminar(expediente(EstadoExpediente.APROBADO, EstadoObservacion.CONFORME), FIN))
                .isInstanceOf(ReglaNegocioException.class);
        var cierre = Cierre.dictaminar(expediente(EstadoExpediente.ENTREGADO, EstadoObservacion.CONFORME), FIN);
        var conConstancia = cierre.emitirConstancia(FIN);
        assertThat(conConstancia.numeroConstancia()).isNotBlank();
        assertThatThrownBy(() -> conConstancia.emitirConstancia(FIN)).hasMessageContaining("ya fue emitida");
    }

    @Test
    void soloUnaPracticaConcluidaQuedaSinValidezOConConstancia() {
        assertThat(CONCLUIDA.invalidar().estado()).isEqualTo(EstadoPractica.SIN_VALIDEZ);
        assertThat(CONCLUIDA.emitirConstancia().estado()).isEqualTo(EstadoPractica.CON_CONSTANCIA);
        assertThatThrownBy(() -> CONCLUIDA.conEstado(EstadoPractica.EN_CURSO).invalidar()).isInstanceOf(ReglaNegocioException.class);
    }
}
