package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

public interface ReporteRepositorio {

    Reporte generar(LocalDate desde, LocalDate hasta);
}
