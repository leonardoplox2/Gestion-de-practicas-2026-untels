package pe.edu.untels.sgpp.practicas.presentacion;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.ServicioNoDisponibleException;

/** Traduce las excepciones del dominio a respuestas HTTP con el mensaje para el usuario. */
@RestControllerAdvice
class ManejadorErrores {

    @ExceptionHandler({PracticaNoEncontradaException.class, ExpedienteNoEncontradoException.class})
    ProblemDetail noEncontrada(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ProblemDetail reglaDeNegocio(ReglaNegocioException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(NoAutorizadoException.class)
    ProblemDetail noAutorizado(NoAutorizadoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    ProblemDetail servicioNoDisponible(ServicioNoDisponibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler(RestClientException.class)
    ProblemDetail documentosNoDisponible(RestClientException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo generar el documento: el servicio de documentos no responde");
    }
}
