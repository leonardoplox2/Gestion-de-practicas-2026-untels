package pe.edu.untels.sgpp.practicas.infraestructura.identidad;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.util.function.Supplier;
import pe.edu.untels.sgpp.practicas.dominio.DirectorioUsuarios;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.ServicioNoDisponibleException;
import pe.edu.untels.sgpp.practicas.dominio.UsuarioSistema;

/**
 * CU-36: administra cuentas con la API de administración de Keycloak. Se autentica como el cliente confidencial
 * sgpp-backend (client_credentials), cuya cuenta de servicio solo tiene manage-users, view-users y view-realm.
 */
@Component
class DirectorioKeycloak implements DirectorioUsuarios {

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LISTA = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<Map<String, Object>> OBJETO = new ParameterizedTypeReference<>() {
    };

    private final RestClient cliente;
    private final String realm;
    private final String clienteId;
    private final String secreto;

    DirectorioKeycloak(@Value("${sgpp.keycloak.url}") String url, @Value("${sgpp.keycloak.realm}") String realm,
            @Value("${sgpp.keycloak.cliente}") String clienteId, @Value("${sgpp.keycloak.secreto}") String secreto) {
        this.cliente = RestClient.create(url);
        this.realm = realm;
        this.clienteId = clienteId;
        this.secreto = secreto;
    }

    @Override
    public List<UsuarioSistema> listar(List<String> roles) {
        return protegido(() -> listarEnKeycloak(roles));
    }

    private List<UsuarioSistema> listarEnKeycloak(List<String> roles) {
        String token = token();
        Map<String, Map<String, Object>> porId = new LinkedHashMap<>();
        Map<String, List<String>> rolesPorId = new LinkedHashMap<>();
        for (String rol : roles) {
            for (Map<String, Object> u : get(token, "/roles/" + rol + "/users?max=500", LISTA)) {
                String id = (String) u.get("id");
                porId.putIfAbsent(id, u);
                rolesPorId.computeIfAbsent(id, k -> new ArrayList<>()).add(rol);
            }
        }
        return porId.values().stream().map(u -> {
            String id = (String) u.get("id");
            return new UsuarioSistema(id, (String) u.get("username"), (String) u.get("firstName"), (String) u.get("lastName"),
                    (String) u.get("email"), rolesPorId.get(id), Boolean.TRUE.equals(u.get("enabled")));
        }).sorted((a, b) -> a.usuario().compareTo(b.usuario())).toList();
    }

    @Override
    public void crear(String usuario, String nombre, String apellido, String correo, String rol, String claveTemporal) {
        protegido(() -> {
            crearEnKeycloak(usuario, nombre, apellido, correo, rol, claveTemporal);
            return null;
        });
    }

    private void crearEnKeycloak(String usuario, String nombre, String apellido, String correo, String rol, String claveTemporal) {
        String token = token();
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("username", usuario);
        cuerpo.put("firstName", nombre);
        cuerpo.put("lastName", apellido);
        if (correo != null && !correo.isBlank()) {
            cuerpo.put("email", correo);
            cuerpo.put("emailVerified", true);
        }
        cuerpo.put("enabled", true);
        cuerpo.put("credentials", List.of(Map.of("type", "password", "value", claveTemporal, "temporary", true)));
        URI ubicacion = cliente.post().uri(admin("/users")).header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).body(cuerpo).retrieve().toBodilessEntity().getHeaders().getLocation();
        String id = ubicacion.getPath().substring(ubicacion.getPath().lastIndexOf('/') + 1);
        asignar(token, id, List.of(rol), true);
    }

    @Override
    public void cambiarRol(String usuario, String rolNuevo, List<String> rolesDelSistema) {
        protegido(() -> {
            cambiarRolEnKeycloak(usuario, rolNuevo, rolesDelSistema);
            return null;
        });
    }

    private void cambiarRolEnKeycloak(String usuario, String rolNuevo, List<String> rolesDelSistema) {
        String token = token();
        String id = idDe(token, usuario);
        List<String> actuales = get(token, "/users/" + id + "/role-mappings/realm", LISTA).stream()
                .map(r -> (String) r.get("name")).filter(rolesDelSistema::contains).toList();
        if (!actuales.isEmpty()) {
            asignar(token, id, actuales, false);
        }
        asignar(token, id, List.of(rolNuevo), true);
    }

    @Override
    public void habilitar(String usuario, boolean habilitado) {
        protegido(() -> {
            String token = token();
            String id = idDe(token, usuario);
            // Se envía la representación completa: con el perfil de usuario de Keycloak, un PUT parcial borra atributos.
            Map<String, Object> representacion = new LinkedHashMap<>(get(token, "/users/" + id, OBJETO));
            representacion.put("enabled", habilitado);
            return cliente.put().uri(admin("/users/" + id)).header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON).body(representacion).retrieve().toBodilessEntity();
        });
    }

    private static <T> T protegido(Supplier<T> accion) {
        try {
            return accion.get();
        } catch (HttpClientErrorException.Conflict e) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese usuario o correo");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("No se pudo completar la operación: Keycloak no responde", e);
        }
    }

    private void asignar(String token, String id, List<String> roles, boolean agregar) {
        List<Map<String, Object>> representaciones = roles.stream().map(r -> get(token, "/roles/" + r, OBJETO)).toList();
        var peticion = agregar ? cliente.post() : cliente.method(org.springframework.http.HttpMethod.DELETE);
        peticion.uri(admin("/users/" + id + "/role-mappings/realm")).header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).body(representaciones).retrieve().toBodilessEntity();
    }

    private String idDe(String token, String usuario) {
        return get(token, "/users?exact=true&username=" + usuario, LISTA).stream().findFirst()
                .map(u -> (String) u.get("id"))
                .orElseThrow(() -> new ReglaNegocioException("No existe el usuario " + usuario));
    }

    private <T> T get(String token, String ruta, ParameterizedTypeReference<T> tipo) {
        return cliente.get().uri(admin(ruta)).header(HttpHeaders.AUTHORIZATION, "Bearer " + token).retrieve().body(tipo);
    }

    private String admin(String ruta) {
        return "/admin/realms/" + realm + ruta;
    }

    private String token() {
        var formulario = new LinkedMultiValueMap<String, String>();
        formulario.add("grant_type", "client_credentials");
        formulario.add("client_id", clienteId);
        formulario.add("client_secret", secreto);
        Map<String, Object> respuesta = cliente.post().uri("/realms/" + realm + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(formulario).retrieve().body(OBJETO);
        return (String) respuesta.get("access_token");
    }
}
