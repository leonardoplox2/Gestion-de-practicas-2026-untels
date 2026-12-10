package pe.edu.untels.sgpp.practicas.dominio;

/** Un servicio externo (por ejemplo, el proveedor de identidad) no respondió. */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
