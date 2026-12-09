package pe.edu.untels.sgpp.practicas.dominio;

public class PracticaNoEncontradaException extends RuntimeException {

    public PracticaNoEncontradaException(String estudianteUsuario) {
        super("El estudiante " + estudianteUsuario + " no tiene una práctica registrada");
    }
}
