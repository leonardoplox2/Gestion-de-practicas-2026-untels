package pe.edu.untels.sgpp.documentos.presentacion;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.documentos.aplicacion.GenerarFormato;
import pe.edu.untels.sgpp.documentos.dominio.Formato;

/** CU-13: lo llama el servicio practicas con el token del usuario. */
@RestController
@RequestMapping("/api/documentos")
public class FormatoController {

    private final GenerarFormato generar;

    public FormatoController(GenerarFormato generar) {
        this.generar = generar;
    }

    @PostMapping(value = "/formatos", produces = MediaType.APPLICATION_PDF_VALUE)
    public byte[] formato(@RequestBody Formato formato) {
        return generar.pdf(formato);
    }
}
