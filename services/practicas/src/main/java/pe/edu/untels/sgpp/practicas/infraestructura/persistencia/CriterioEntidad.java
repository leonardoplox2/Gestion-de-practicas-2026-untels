package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;

@Entity
@Table(name = "criterio")
class CriterioEntidad {

    @Id
    String codigo;
    String seccion;
    String criterio;
    String observacionTipo;
    int orden;
    boolean vigente;

    Criterio aDominio() {
        return new Criterio(codigo, seccion, criterio, observacionTipo);
    }
}
