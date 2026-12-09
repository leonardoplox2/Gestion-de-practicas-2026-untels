package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;

@Entity
@Table(name = "expediente")
class ExpedienteEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long practicaId;
    String estudianteUsuario;
    @Enumerated(EnumType.STRING)
    EstadoExpediente estado;
    LocalDate fechaPresentacion;
    boolean fueraDePlazo;
    String docenteRevisor;
    @Enumerated(EnumType.STRING)
    EstadoObservacion resultado;
    LocalDate fechaEnvio;
    String comentarioDevolucion;
    LocalDate fechaEntrega;
    Long expedienteAnteriorId;

    static ExpedienteEntidad de(Expediente e) {
        var entidad = new ExpedienteEntidad();
        entidad.id = e.id();
        entidad.practicaId = e.practicaId();
        entidad.estudianteUsuario = e.estudianteUsuario();
        entidad.estado = e.estado();
        entidad.fechaPresentacion = e.fechaPresentacion();
        entidad.fueraDePlazo = e.fueraDePlazo();
        entidad.docenteRevisor = e.docenteRevisor();
        entidad.resultado = e.resultado();
        entidad.fechaEnvio = e.fechaEnvio();
        entidad.comentarioDevolucion = e.comentarioDevolucion();
        entidad.fechaEntrega = e.fechaEntrega();
        entidad.expedienteAnteriorId = e.expedienteAnteriorId();
        return entidad;
    }

    Expediente aDominio() {
        return new Expediente(id, practicaId, estudianteUsuario, estado, fechaPresentacion, fueraDePlazo, docenteRevisor, resultado, fechaEnvio,
                comentarioDevolucion, fechaEntrega, expedienteAnteriorId);
    }
}
