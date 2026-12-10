package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.util.List;

/**
 * Documento oficial generado desde un formato del reglamento (CU-13): F-01 carta de presentación,
 * F-03 carta de compromiso, F-04 ficha, F-05 certificado, dictamen y constancia.
 */
public record Formato(
        String codigo,
        String titulo,
        String numero,
        LocalDate fecha,
        String destinatario,
        List<String> parrafos,
        List<Dato> datos,
        String firmante,
        String cargo) {

    public record Dato(String etiqueta, String valor) {
    }
}
