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

    @Test
    void permitePreflightCorsDelFrontend() {
        cliente.options().uri("http://localhost:8080/api/practicas/yo")
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:4200");
    }
}
