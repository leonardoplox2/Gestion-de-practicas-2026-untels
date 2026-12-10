package pe.edu.untels.sgpp.practicas.dominio;

/** Puerto hacia el servicio documentos para los formatos del reglamento (CU-13). */
public interface GeneradorDocumentos {

    byte[] pdf(Formato formato);
}
