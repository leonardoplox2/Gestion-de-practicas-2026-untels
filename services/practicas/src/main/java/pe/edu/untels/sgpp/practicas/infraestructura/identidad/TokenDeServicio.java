package pe.edu.untels.sgpp.practicas.infraestructura.identidad;

import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Token de la cuenta de servicio sgpp-backend (client_credentials) para hablar con otros servicios sin un usuario
 * de por medio: la API de administración de Keycloak (CU-36) y el microservicio notificaciones (CU-34). Se reutiliza
 * hasta 30 s antes de que venza.
 */
@Component
public class TokenDeServicio {

    private static final ParameterizedTypeReference<Map<String, Object>> OBJETO = new ParameterizedTypeReference<>() {
    };

    private final RestClient cliente;
    private final String realm;
    private final String clienteId;
    private final String secreto;
    private String token;
    private Instant vence = Instant.EPOCH;

    TokenDeServicio(@Value("${sgpp.keycloak.url}") String url, @Value("${sgpp.keycloak.realm}") String realm,
            @Value("${sgpp.keycloak.cliente}") String clienteId, @Value("${sgpp.keycloak.secreto}") String secreto) {
        this.cliente = RestClient.create(url);
        this.realm = realm;
        this.clienteId = clienteId;
        this.secreto = secreto;
    }

    public synchronized String token() {
        if (token == null || Instant.now().isAfter(vence)) {
            var formulario = new LinkedMultiValueMap<String, String>();
            formulario.add("grant_type", "client_credentials");
            formulario.add("client_id", clienteId);
            formulario.add("client_secret", secreto);
            Map<String, Object> respuesta = cliente.post().uri("/realms/" + realm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(formulario).retrieve().body(OBJETO);
            token = (String) respuesta.get("access_token");
            long segundos = ((Number) respuesta.getOrDefault("expires_in", 60)).longValue();
            vence = Instant.now().plusSeconds(Math.max(0, segundos - 30));
        }
        return token;
    }
}
