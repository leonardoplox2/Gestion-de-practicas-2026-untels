package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import pe.edu.untels.sgpp.practicas.dominio.Docente;

@Entity
@Table(name = "docente")
class DocenteEntidad {

    @Id
    String usuario;
    String nombre;

    Docente aDominio() {
        return new Docente(usuario, nombre);
    }
}
