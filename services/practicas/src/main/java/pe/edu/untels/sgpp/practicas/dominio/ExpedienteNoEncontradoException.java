package pe.edu.untels.sgpp.practicas.dominio;

public class ExpedienteNoEncontradoException extends RuntimeException {

    public ExpedienteNoEncontradoException(Long id) {
        super("No existe el expediente " + id);
    }
}
