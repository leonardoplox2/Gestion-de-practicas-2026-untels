package pe.edu.untels.sgpp.practicas.dominio;

/** Puerto hacia el servicio documentos, que convierte el memorándum en PDF. */
public interface GeneradorMemorandum {

    byte[] pdf(Memorandum memorandum);
}
