package pe.edu.untels.sgpp.documentos.presentacion;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.documentos.aplicacion.GenerarMemorandum;
import pe.edu.untels.sgpp.documentos.dominio.Memorandum;

/** Lo llama el servicio practicas con el token del usuario (REST síncrono, plan E2). */
@RestController
@RequestMapping("/api/documentos")
public class MemorandumController {

    private final GenerarMemorandum generar;

    public MemorandumController(GenerarMemorandum generar) {
        this.generar = generar;
    }

    @PostMapping(value = "/memorandums", produces = MediaType.APPLICATION_PDF_VALUE)
    public byte[] memorandum(@RequestBody Memorandum memorandum) {
        return generar.pdf(memorandum);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail datosInvalidos(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
