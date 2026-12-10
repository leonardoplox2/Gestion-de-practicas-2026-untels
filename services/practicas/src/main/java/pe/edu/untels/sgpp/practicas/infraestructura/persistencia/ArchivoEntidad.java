package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** PDF del expediente; en tabla aparte para que las bandejas no carguen los archivos. */
@Entity
@Table(name = "archivo_expediente")
class ArchivoEntidad {

    static final String INFORME = "INFORME";
    static final String DECLARACION_JURADA = "DECLARACION_JURADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long expedienteId;
    String tipo;
    String nombre;
    byte[] contenido;

    static ArchivoEntidad de(Long expedienteId, String tipo, String nombre, byte[] contenido) {
        var archivo = new ArchivoEntidad();
        archivo.expedienteId = expedienteId;
        archivo.tipo = tipo;
        archivo.nombre = nombre;
        archivo.contenido = contenido;
        return archivo;
    }
}
