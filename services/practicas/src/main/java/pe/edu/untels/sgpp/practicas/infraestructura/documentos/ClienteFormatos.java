package pe.edu.untels.sgpp.practicas.infraestructura.documentos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pe.edu.untels.sgpp.practicas.dominio.Formato;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorDocumentos;

/** CU-13: pide al servicio documentos el PDF de un formato, con el token del usuario. */
@Component
class ClienteFormatos implements GeneradorDocumentos {

    private final RestClient cliente;

    ClienteFormatos(@Value("${sgpp.documentos-url}") String url) {
        this.cliente = RestClient.create(url);
    }

    @Override
    public byte[] pdf(Formato formato) {
        return cliente.post().uri("/api/documentos/formatos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ClienteDocumentos.tokenActual())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_PDF)
                .body(formato)
                .retrieve()
                .body(byte[].class);
    }
}
