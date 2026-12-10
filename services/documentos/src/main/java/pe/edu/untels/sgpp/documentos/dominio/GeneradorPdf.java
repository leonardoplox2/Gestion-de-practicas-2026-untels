package pe.edu.untels.sgpp.documentos.dominio;

/** Puerto: convierte un documento en PDF. */
public interface GeneradorPdf {

    byte[] memorandum(Memorandum memorandum);

    byte[] formato(Formato formato);
}
