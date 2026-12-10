package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import pe.edu.untels.sgpp.practicas.dominio.DecisionDocente;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.OrigenObservacion;

@Entity
@Table(name = "observacion")
class ObservacionEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long expedienteId;
    int numero;
    String codigoCriterio;
    String seccion;
    @Enumerated(EnumType.STRING)
    EstadoObservacion estado;
    String texto;
    @Enumerated(EnumType.STRING)
    OrigenObservacion origen;
    String generadoPor;
    @Enumerated(EnumType.STRING)
    DecisionDocente decision;
    @Enumerated(EnumType.STRING)
    EstadoObservacion estadoIa;
    String textoIa;

    static ObservacionEntidad de(Observacion o) {
        var e = new ObservacionEntidad();
        e.id = o.id();
        e.expedienteId = o.expedienteId();
        e.numero = o.numero();
        e.codigoCriterio = o.codigoCriterio();
        e.seccion = o.seccion();
        e.estado = o.estado();
        e.texto = o.texto();
        e.origen = o.origen();
        e.generadoPor = o.generadoPor();
        e.decision = o.decision();
        e.estadoIa = o.estadoIa();
        e.textoIa = o.textoIa();
        return e;
    }

    Observacion aDominio() {
        return new Observacion(id, expedienteId, numero, codigoCriterio, seccion, estado, texto, origen, generadoPor, decision, estadoIa,
                textoIa);
    }
}
