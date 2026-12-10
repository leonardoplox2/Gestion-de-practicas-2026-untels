package pe.edu.untels.sgpp.notificaciones.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class AvisoTest {

    @Test
    void recortaElMensajeLargoYQuitaDestinatariosRepetidos() {
        Aviso aviso = new Aviso(List.of("rol:DIRECTOR", " rol:DIRECTOR "), "x".repeat(600));
        assertThat(aviso.destinatarios()).containsExactly("rol:DIRECTOR");
        assertThat(aviso.mensaje()).hasSize(Aviso.LARGO_MENSAJE);
    }

    @Test
    void exigeDestinatarioYMensaje() {
        assertThatThrownBy(() -> new Aviso(List.of(), "Hola")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Aviso(List.of(" "), "Hola")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Aviso(List.of("ana"), "  ")).isInstanceOf(IllegalArgumentException.class);
    }
}
