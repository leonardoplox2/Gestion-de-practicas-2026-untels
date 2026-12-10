package pe.edu.untels.sgpp.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada único del sistema. Exige un JWT válido de Keycloak en toda petición
 * y la enruta al microservicio correspondiente; los roles los valida cada servicio (SPEC E3).
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
