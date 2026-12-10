package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Practica;

@Entity
@Table(name = "practica")
class PracticaEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    static PracticaEntidad de(Practica p) {
        var e = new PracticaEntidad();
        e.id = p.id();
        e.estudianteUsuario = p.estudianteUsuario();
        e.estudianteNombre = p.estudianteNombre();
        e.codigoEstudiante = p.codigoEstudiante();
        e.entidad = p.entidad();
        e.fechaInicio = p.fechaInicio();
        e.fechaFin = p.fechaFin();
        e.horas = p.horas();
        e.estado = p.estado();
        return e;
    }

    Practica aDominio() {
        return new Practica(id, estudianteUsuario, estudianteNombre, codigoEstudiante, entidad,
                fechaInicio, fechaFin, horas, estado);
    }
}
