package pe.edu.untels.sgpp.practicas.presentacion;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.practicas.aplicacion.ConsultarMiPractica;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;

@RestController
@RequestMapping("/api/practicas")
public class PracticaController {

    private final ConsultarMiPractica consultarMiPractica;

    public PracticaController(ConsultarMiPractica consultarMiPractica) {
        this.consultarMiPractica = consultarMiPractica;
    }

    @GetMapping("/yo")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public Practica miPractica(@AuthenticationPrincipal Jwt token) {
        return consultarMiPractica.ejecutar(token.getClaimAsString("preferred_username"));
    }

    @ExceptionHandler(PracticaNoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrada(PracticaNoEncontradaException e) {
        return e.getMessage();
    }
}
