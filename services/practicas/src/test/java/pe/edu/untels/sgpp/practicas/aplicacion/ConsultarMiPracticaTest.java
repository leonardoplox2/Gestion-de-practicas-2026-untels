package pe.edu.untels.sgpp.practicas.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;

class ConsultarMiPracticaTest {

    private final Practica practica = new Practica(1L, "estudiante.demo", "Ana Estudiante", "2223110001",
            "Empresa Demo S.A.C.", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 1), 300,
            EstadoPractica.CONCLUIDA);

    private final ConsultarMiPractica casoDeUso = new ConsultarMiPractica(
            usuario -> usuario.equals("estudiante.demo") ? Optional.of(practica) : Optional.empty());

    @Test
    void devuelveLaPracticaDelEstudiante() {
        assertThat(casoDeUso.ejecutar("estudiante.demo")).isEqualTo(practica);
    }

    @Test
    void fallaSiElEstudianteNoTienePractica() {
        assertThatThrownBy(() -> casoDeUso.ejecutar("otro.estudiante"))
                .isInstanceOf(PracticaNoEncontradaException.class);
    }
}
