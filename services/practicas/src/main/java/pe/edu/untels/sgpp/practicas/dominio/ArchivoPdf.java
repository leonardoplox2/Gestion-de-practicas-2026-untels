package pe.edu.untels.sgpp.practicas.dominio;

import java.util.Arrays;

/** Archivo PDF subido por el estudiante; se valida por su firma %PDF, no por la extensión. */
public record ArchivoPdf(String nombre, byte[] contenido) {

    private static final byte[] FIRMA_PDF = {'%', 'P', 'D', 'F'};

    public ArchivoPdf {
        if (contenido == null || contenido.length < FIRMA_PDF.length
                || !Arrays.equals(contenido, 0, FIRMA_PDF.length, FIRMA_PDF, 0, FIRMA_PDF.length)) {
            throw new ReglaNegocioException("El archivo " + nombre + " no es un PDF válido");
        }
    }
}
