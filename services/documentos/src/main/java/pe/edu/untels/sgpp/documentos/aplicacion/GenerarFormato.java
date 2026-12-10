package pe.edu.untels.sgpp.documentos.aplicacion;

import org.springframework.stereotype.Service;
import pe.edu.untels.sgpp.documentos.dominio.Formato;
import pe.edu.untels.sgpp.documentos.dominio.GeneradorPdf;

/** CU-13: genera el PDF de un formato del reglamento con los datos del expediente. */
@Service
public class GenerarFormato {

    private final GeneradorPdf generador;

    public GenerarFormato(GeneradorPdf generador) {
        this.generador = generador;
    }

    public byte[] pdf(Formato formato) {
        return generador.formato(formato);
    }
}
