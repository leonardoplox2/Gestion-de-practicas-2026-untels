package pe.edu.untels.sgpp.practicas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pe.edu.untels.sgpp.practicas.dominio.Plaza.TipoFormalizacion;

/** CU-08 a CU-15: reglas de la plaza y su formalización. */
class PlazaTest {

    private static final LocalDate INICIO = LocalDate.of(2027, 1, 4);

    private static Plaza plaza(LocalDate fin) {
        return Plaza.registrar(1L, "20601234567", "Tienda S.A.C.", null, "Sistemas", "Rosa", INICIO, fin, false, 300, 30);
    }

    @Test
    void elPeriodoDebeAlcanzarLasHorasMinimasSinPasarElMaximoSemanal() {
        assertThatThrownBy(() -> plaza(INICIO.plusWeeks(9))).isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Art. 21");
        assertThat(plaza(INICIO.plusWeeks(10)).fechaFin()).isEqualTo(INICIO.plusWeeks(10));
    }

    @Test
    void validaElRuc() {
        assertThatThrownBy(() -> Plaza.registrar(1L, "123", "X", null, "A", "J", INICIO, INICIO.plusMonths(4), false, 300, 30))
                .hasMessageContaining("RUC");
    }

    @Test
    void laFormalizacionSigueElOrdenDelReglamento() {
        var plaza = plaza(INICIO.plusMonths(4));
        assertThatThrownBy(() -> plaza.formalizar(TipoFormalizacion.CONVENIO, "CV-1", INICIO)).hasMessageContaining("Art. 20");
        var apta = plaza.verificarEntidad(true, null);
        assertThatThrownBy(() -> apta.formalizar(TipoFormalizacion.CONVENIO, "CV-1", INICIO)).hasMessageContaining("F-03");
        var formalizada = apta.firmarCompromiso(INICIO).formalizar(TipoFormalizacion.CONVENIO, "CV-1", INICIO);
        assertThatThrownBy(() -> formalizada.asignarSupervisor("docente.demo")).hasMessageContaining("F-04");
        assertThat(formalizada.registrarFicha(INICIO).asignarSupervisor("docente.demo").docenteSupervisor()).isEqualTo("docente.demo");
    }

    @Test
    void rechazarLaEntidadExigeMotivo() {
        assertThatThrownBy(() -> plaza(INICIO.plusMonths(4)).verificarEntidad(false, "")).isInstanceOf(ReglaNegocioException.class);
    }
}
