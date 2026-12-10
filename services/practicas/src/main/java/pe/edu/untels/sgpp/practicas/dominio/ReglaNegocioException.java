package pe.edu.untels.sgpp.practicas.dominio;

/** Una regla del reglamento o del flujo impide la operación. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
