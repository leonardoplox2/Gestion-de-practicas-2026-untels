package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Practica;

@Entity
@Table(name = "practica")
class PracticaEntidad {

    @Id
    Long id;
    String estudianteUsuario;
    String estudianteNombre;
    String codigoEstudiante;
    String entidad;
    LocalDate fechaInicio;
    LocalDate fechaFin;
    int horas;
    @Enumerated(EnumType.STRING)
    EstadoPractica estado;

    Practica aDominio() {
        return new Practica(id, estudianteUsuario, estudianteNombre, codigoEstudiante, entidad,
                fechaInicio, fechaFin, horas, estado);
    }
}
