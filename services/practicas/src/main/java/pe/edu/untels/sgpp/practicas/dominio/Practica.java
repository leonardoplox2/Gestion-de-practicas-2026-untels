package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** Práctica preprofesional de un estudiante. El usuario es el de Keycloak (preferred_username). */
public record Practica(
        Long id,
        String estudianteUsuario,
        String estudianteNombre,
        String codigoEstudiante,
        String entidad,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        int horas,
        EstadoPractica estado) {
}
