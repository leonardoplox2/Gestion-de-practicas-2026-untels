package pe.edu.untels.sgpp.documentos.infraestructura.pdf;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pe.edu.untels.sgpp.documentos.dominio.Memorandum;
import pe.edu.untels.sgpp.documentos.dominio.Memorandum.Fila;

class GeneradorPdfOpenHtmlTest {

    @Test
    void generaUnPdfAunqueElTextoTengaCaracteresEspeciales() {
        var memorandum = new Memorandum("001-2026-CPPP-FIG-UNTELS", LocalDate.of(2026, 12, 10), "Pedro Presidente",
                "Diana Docente", 1L, "Ana Estudiante", "2223110001", "Empresa Demo S.A.C.",
                List.of(new Fila(1, "Estructura", "Cumple: tiene todas las secciones", "CONFORME"),
                        new Fila(2, "Anexos", "Falta el anexo A3 <F-05> & la constancia", "OBSERVADO")),
                "OBSERVADO", true);

        byte[] pdf = new GeneradorPdfOpenHtml().memorandum(memorandum);

        assertThat(new String(pdf, 0, 5, StandardCharsets.ISO_8859_1)).isEqualTo("%PDF-");
        assertThat(pdf.length).isGreaterThan(5_000);
    }
}
