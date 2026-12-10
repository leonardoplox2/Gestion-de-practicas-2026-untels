package pe.edu.untels.sgpp.practicas.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;

class ConsultarMiPracticaTest {

    private final Practica practica = new Practica(1L, "estudiante.demo", "Ana Estudiante", "2223110001",
            "Empresa Demo S.A.C.", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 9, 1), 300,
            EstadoPractica.CONCLUIDA);

    private final PracticaRepositorio repositorio = mock(PracticaRepositorio.class);
    private final ConsultarMiPractica casoDeUso = new ConsultarMiPractica(repositorio);

    {
        when(repositorio.buscarPorEstudiante(anyString())).thenReturn(Optional.empty());
        when(repositorio.buscarPorEstudiante("estudiante.demo")).thenReturn(Optional.of(practica));
    }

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
