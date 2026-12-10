package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** CU-38 y CU-44. */
class ComunesTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);

    @Test
    void unCasoSeResuelveUnaSolaVezYConResolucionEscrita() {
        CasoNoContemplado caso = CasoNoContemplado.registrar(1L, "Entidad cerrada", "director.demo", HOY);
        assertThatThrownBy(() -> caso.resolver(" ", "coordinador.demo", HOY)).isInstanceOf(ReglaNegocioException.class);
        CasoNoContemplado resuelto = caso.resolver("Se reconocen las horas", "coordinador.demo", HOY);
        assertThat(resuelto.estado()).isEqualTo(CasoNoContemplado.Estado.RESUELTO);
        assertThatThrownBy(() -> resuelto.resolver("Otra", "director.demo", HOY)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void unCriterioDelBancoExigeCodigoYTextos() {
        assertThatThrownBy(() -> new CriterioBanco("obs1", "S", "C", "O", 1, true)).isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> new CriterioBanco("OBS-20", "S", "", "O", 1, true)).isInstanceOf(ReglaNegocioException.class);
        assertThat(new CriterioBanco("OBS-20", " Anexos ", "C", "O", 20, true).seccion()).isEqualTo("Anexos");
    }
}
