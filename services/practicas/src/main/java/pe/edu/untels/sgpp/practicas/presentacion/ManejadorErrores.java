package pe.edu.untels.sgpp.practicas.presentacion;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import pe.edu.untels.sgpp.practicas.dominio.AccesoDenegado;
import pe.edu.untels.sgpp.practicas.dominio.Auditoria;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.ServicioNoDisponibleException;

/** Traduce las excepciones del dominio a respuestas HTTP con el mensaje para el usuario. */
@RestControllerAdvice
class ManejadorErrores {

    private final Auditoria auditoria;
    private final Clock reloj;

    ManejadorErrores(Auditoria auditoria, Clock reloj) {
        this.auditoria = auditoria;
        this.reloj = reloj;
    }

    @ExceptionHandler({PracticaNoEncontradaException.class, ExpedienteNoEncontradoException.class})
    ProblemDetail noEncontrada(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ProblemDetail reglaDeNegocio(ReglaNegocioException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Rol sin permiso (@PreAuthorize) o recurso de otra persona: se responde 403 y queda en la auditoría. */
    @ExceptionHandler({NoAutorizadoException.class, AccessDeniedException.class})
    ProblemDetail noAutorizado(RuntimeException e, HttpServletRequest peticion) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usuario = auth instanceof JwtAuthenticationToken t ? t.getToken().getClaimAsString("preferred_username")
                : auth == null ? "anónimo" : auth.getName();
        String roles = auth == null ? "" : auth.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", "")).collect(Collectors.joining(","));
        String recurso = peticion.getRequestURI() + (peticion.getQueryString() == null ? "" : "?" + peticion.getQueryString());
        auditoria.registrar(new AccesoDenegado(LocalDateTime.now(reloj), usuario, roles, peticion.getMethod(), recurso,
                e.getMessage() == null ? "Acceso denegado" : e.getMessage()));
        String detalle = e instanceof NoAutorizadoException ? e.getMessage() : "No tienes permiso para esta operación";
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, detalle);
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
