package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** CU-16 «include» CU-17: jornada máxima del Art. 21. */
class RegistroHorasTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 12, 7);
    private static final Practica EN_CURSO = new Practica(4L, "e", "E", "1", "X", LocalDate.of(2026, 10, 1),
            LocalDate.of(2027, 1, 15), 0, EstadoPractica.EN_CURSO);

    private static RegistroHoras registrar(List<RegistroHoras> previos, LocalDate fecha, int horas) {
        return RegistroHoras.registrar(EN_CURSO, previos, fecha, horas, "Desarrollo", LUNES.plusDays(14), 6, 30);
    }

    @Test
    void noPasaDeSeisHorasAlDia() {
        var previos = List.of(new RegistroHoras(1L, 4L, LUNES, 4, "x"));
        assertThatThrownBy(() -> registrar(previos, LUNES, 3)).hasMessageContaining("6 h por día");
        assertThat(registrar(previos, LUNES, 2).horas()).isEqualTo(2);
    }

    @Test
    void noPasaDeTreintaHorasALaSemana() {
        var previos = List.of(new RegistroHoras(1L, 4L, LUNES, 6, "x"), new RegistroHoras(2L, 4L, LUNES.plusDays(1), 6, "x"),
                new RegistroHoras(3L, 4L, LUNES.plusDays(2), 6, "x"), new RegistroHoras(4L, 4L, LUNES.plusDays(3), 6, "x"),
                new RegistroHoras(5L, 4L, LUNES.plusDays(4), 6, "x"));
        assertThatThrownBy(() -> registrar(previos, LUNES.plusDays(5), 1)).hasMessageContaining("30 h por semana");
        assertThat(registrar(previos, LUNES.plusDays(7), 6)).isNotNull();
    }

    @Test
    void noSeRegistranDiasFuturosNiFueraDelPeriodo() {
        assertThatThrownBy(() -> registrar(List.of(), LUNES.plusDays(15), 4)).hasMessageContaining("futuros");
        assertThatThrownBy(() -> registrar(List.of(), LocalDate.of(2026, 9, 30), 4)).hasMessageContaining("periodo");
    }

    @Test
    void elCertificadoExigeLasHorasMinimas() {
        assertThatThrownBy(() -> Certificado.emitir(EN_CURSO.conHoras(288), LUNES, "Bueno", "Rosa", 300))
                .hasMessageContaining("300 h");
        assertThat(Certificado.emitir(EN_CURSO.conHoras(300), LUNES, "Bueno", "Rosa", 300).horas()).isEqualTo(300);
    }
}
