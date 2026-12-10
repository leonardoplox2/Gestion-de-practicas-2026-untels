package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** CU-01 a CU-07: reglas de la solicitud de carta de presentación. */
class SolicitudTest {

    private static final DatosAcademicos FIORELLA = new DatosAcademicos("estudiante5.demo", "Fiorella", "2223110005", 7, 150);
    private static final LocalDateTime LUNES = LocalDateTime.of(2026, 12, 7, 9, 0);

    @Test
    void cumpleConSextoCicloOCon141Creditos() {
        assertThat(new DatosAcademicos("a", "A", "1", 6, 0).cumpleRequisitos(6, 141)).isTrue();
        assertThat(new DatosAcademicos("b", "B", "2", 5, 141).cumpleRequisitos(6, 141)).isTrue();
        assertThat(new DatosAcademicos("c", "C", "3", 5, 140).cumpleRequisitos(6, 141)).isFalse();
    }

    @Test
    void laSolicitudSeObservaSeSubsanaYSeAprueba() {
        var practica = Practica.solicitar(FIORELLA, "Empresa X");
        assertThat(practica.estado()).isEqualTo(EstadoPractica.SOLICITADA);

        var observada = practica.observarSolicitud();
        assertThat(observada.estado()).isEqualTo(EstadoPractica.SOLICITUD_OBSERVADA);
        assertThatThrownBy(observada::emitirCarta).isInstanceOf(ReglaNegocioException.class);

        var subsanada = observada.subsanarSolicitud("Empresa Y");
        assertThat(subsanada.estado()).isEqualTo(EstadoPractica.SOLICITADA);
        assertThat(subsanada.entidad()).isEqualTo("Empresa Y");
        assertThat(subsanada.emitirCarta().estado()).isEqualTo(EstadoPractica.CARTA_EMITIDA);
    }

    @Test
    void observarExigeMotivo() {
        var solicitud = Solicitud.nueva(1L, FIORELLA, LUNES);
        assertThatThrownBy(() -> solicitud.observar(" ")).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void venceA_las48HorasSiNoHayCarta() {
        var solicitud = Solicitud.nueva(1L, FIORELLA, LUNES);
        assertThat(solicitud.vencida(LUNES.plusHours(47), 48)).isFalse();
        assertThat(solicitud.vencida(LUNES.plusHours(48), 48)).isTrue();
        assertThat(solicitud.emitirCarta("001", LocalDate.of(2026, 12, 8)).vencida(LUNES.plusDays(5), 48)).isFalse();
    }

    @Test
    void subsanarReiniciaElPlazo() {
        var solicitud = Solicitud.nueva(1L, FIORELLA, LUNES).observar("Falta la entidad");
        assertThat(solicitud.subsanar(LUNES.plusDays(3)).vencida(LUNES.plusDays(3).plusHours(1), 48)).isFalse();
    }
}
