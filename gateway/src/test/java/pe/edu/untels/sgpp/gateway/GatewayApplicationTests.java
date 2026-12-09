package pe.edu.untels.sgpp.gateway;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(properties = "PRACTICAS_URL=http://localhost:1")
@AutoConfigureWebTestClient
class GatewayApplicationTests {

    @Autowired
    WebTestClient cliente;

    @Test
    void rechazaPeticionSinToken() {
        cliente.get().uri("/api/practicas/yo").exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void conTokenEnrutaHaciaPracticas() {
        // El servicio destino no está levantado: la pasarela responde 5xx, no 401.
        cliente.mutateWith(mockJwt()).get().uri("/api/practicas/yo").exchange()
                .expectStatus().is5xxServerError();
    }
}
