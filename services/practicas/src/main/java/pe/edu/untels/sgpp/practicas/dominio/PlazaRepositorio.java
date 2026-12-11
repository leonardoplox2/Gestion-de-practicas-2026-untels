package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface PlazaRepositorio {

    Plaza guardar(Plaza plaza);

    Optional<Plaza> buscar(Long practicaId);

    List<Plaza> listar();

    /** RUC de la entidad que representa un usuario con rol ENTIDAD. */
    Optional<String> rucDelUsuario(String usuario);

    /** CU-34: cuentas de los representantes de una entidad. */
    List<String> usuariosDeEntidad(String ruc);

    /** CU-36: vincula la cuenta de un representante con el RUC de su entidad. */
    void vincularEntidad(String usuario, String ruc);
}
