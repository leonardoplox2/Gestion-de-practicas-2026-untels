package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.Reporte;
import pe.edu.untels.sgpp.practicas.dominio.ReporteRepositorio;

/** CU-35: reporte de prácticas por periodo (Art. 12 y 13). */
@Service
public class GenerarReporte {

    private final ReporteRepositorio reportes;

    public GenerarReporte(ReporteRepositorio reportes) {
        this.reportes = reportes;
    }

    @Transactional(readOnly = true)
    public Reporte del(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ReglaNegocioException("Indica un periodo válido: la fecha inicial no puede ser posterior a la final");
        }
        if (desde.plusYears(5).isBefore(hasta)) {
            throw new ReglaNegocioException("El periodo del reporte no puede pasar de 5 años");
        }
        return reportes.generar(desde, hasta);
    }
}
