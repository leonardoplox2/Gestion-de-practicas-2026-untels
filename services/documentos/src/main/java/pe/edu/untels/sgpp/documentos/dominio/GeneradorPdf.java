package pe.edu.untels.sgpp.documentos.dominio;

/** Puerto: convierte un memorándum en un PDF. */
public interface GeneradorPdf {

    byte[] memorandum(Memorandum memorandum);
}
