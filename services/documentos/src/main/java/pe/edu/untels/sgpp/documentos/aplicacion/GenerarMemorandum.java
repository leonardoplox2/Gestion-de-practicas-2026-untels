package pe.edu.untels.sgpp.documentos.aplicacion;

import org.springframework.stereotype.Service;
import pe.edu.untels.sgpp.documentos.dominio.GeneradorPdf;
import pe.edu.untels.sgpp.documentos.dominio.Memorandum;

/** CU-13: genera el PDF del memorándum con el resultado de la revisión del informe final. */
@Service
public class GenerarMemorandum {

    private final GeneradorPdf generador;

    public GenerarMemorandum(GeneradorPdf generador) {
        this.generador = generador;
    }

    public byte[] pdf(Memorandum memorandum) {
        return generador.memorandum(memorandum);
    }
}
