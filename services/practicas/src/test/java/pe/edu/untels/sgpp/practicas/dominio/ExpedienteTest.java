package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ExpedienteTest {

    private static final int PLAZO_DIAS = 30;
    private static final LocalDate FIN = LocalDate.of(2026, 11, 27);

    private static Practica practica(EstadoPractica estado) {
        return new Practica(1L, "estudiante.demo", "Ana", "2223110001", "Empresa", FIN.minusMonths(3), FIN, 300, estado);
    }

    @Test
    void presentarDentroDelPlazoQuedaPorAsignar() {
        var expediente = Expediente.presentar(practica(EstadoPractica.CONCLUIDA), FIN.plusDays(PLAZO_DIAS), PLAZO_DIAS);

        assertThat(expediente.estado()).isEqualTo(EstadoExpediente.POR_ASIGNAR);
        assertThat(expediente.fueraDePlazo()).isFalse();
        assertThat(expediente.docenteRevisor()).isNull();
    }

    @Test
    void presentarDespuesDelPlazoSeRegistraFueraDePlazo() {
        var expediente = Expediente.presentar(practica(EstadoPractica.CONCLUIDA), FIN.plusDays(PLAZO_DIAS + 1), PLAZO_DIAS);

        assertThat(expediente.fueraDePlazo()).isTrue();
    }

    @Test
    void noSePresentaElInformeDeUnaPracticaEnCurso() {
        assertThatThrownBy(() -> Expediente.presentar(practica(EstadoPractica.EN_CURSO), FIN, PLAZO_DIAS))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void soloSeAceptanArchivosPdf() {
        assertThatThrownBy(() -> new ArchivoPdf("informe.docx", "PK\u0003\u0004".getBytes(StandardCharsets.ISO_8859_1)))
                .isInstanceOf(ReglaNegocioException.class);
        assertThat(new ArchivoPdf("informe.pdf", "%PDF-1.7 ...".getBytes(StandardCharsets.US_ASCII)).nombre())
                .isEqualTo("informe.pdf");
    }

    @Test
    void asignarRevisorPasaAEnRevision() {
        var expediente = Expediente.presentar(practica(EstadoPractica.CONCLUIDA), FIN, PLAZO_DIAS)
                .asignarRevisor("docente.demo");

        assertThat(expediente.estado()).isEqualTo(EstadoExpediente.EN_REVISION);
        assertThat(expediente.docenteRevisor()).isEqualTo("docente.demo");
    }

    @Test
    void noSeReasignaUnExpedienteEnRevision() {
        var enRevision = Expediente.presentar(practica(EstadoPractica.CONCLUIDA), FIN, PLAZO_DIAS)
                .asignarRevisor("docente.demo");

        assertThatThrownBy(() -> enRevision.asignarRevisor("otro.docente"))
                .isInstanceOf(ReglaNegocioException.class);
    }
}
