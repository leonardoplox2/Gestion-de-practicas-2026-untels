package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

/** Registro de accesos denegados (atributo de calidad: seguridad). */
public interface Auditoria {

    void registrar(AccesoDenegado acceso);

    List<AccesoDenegado> recientes(int maximo);
}
