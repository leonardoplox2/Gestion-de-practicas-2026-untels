package pe.edu.untels.sgpp.documentos.dominio;

import java.time.LocalDate;
import java.util.List;

/**
 * Documento oficial desde un formato del reglamento (CU-13): carta de presentación F-01, carta de
 * compromiso F-03, ficha F-04, certificado F-05, dictamen y constancia. Lo arma el servicio practicas.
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

    public Formato {
        if (titulo == null || titulo.isBlank() || fecha == null) {
            throw new IllegalArgumentException("El documento necesita título y fecha");
        }
        parrafos = parrafos == null ? List.of() : parrafos;
        datos = datos == null ? List.of() : datos;
    }
}
