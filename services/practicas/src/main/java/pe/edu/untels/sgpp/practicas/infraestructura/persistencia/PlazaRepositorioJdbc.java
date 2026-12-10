package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Plaza;
import pe.edu.untels.sgpp.practicas.dominio.Plaza.TipoFormalizacion;
import pe.edu.untels.sgpp.practicas.dominio.PlazaRepositorio;

@Repository
class PlazaRepositorioJdbc implements PlazaRepositorio {

    private final JdbcClient jdbc;

    PlazaRepositorioJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Plaza guardar(Plaza p) {
        jdbc.sql("""
                INSERT INTO plaza (practica_id, ruc, razon_social, direccion, area, jefe_inmediato, fecha_inicio, fecha_fin,
                    trabajo_actual, fecha_compromiso, entidad_apta, motivo_rechazo, tipo_documento, numero_documento,
                    fecha_documento, fecha_ficha, docente_supervisor)
                VALUES (:id, :ruc, :razon, :direccion, :area, :jefe, :inicio, :fin, :trabajo, :compromiso, :apta, :motivo,
                    :tipo, :numero, :fechaDoc, :ficha, :supervisor)
                ON CONFLICT (practica_id) DO UPDATE SET ruc = :ruc, razon_social = :razon, direccion = :direccion,
                    area = :area, jefe_inmediato = :jefe, fecha_inicio = :inicio, fecha_fin = :fin, trabajo_actual = :trabajo,
                    fecha_compromiso = :compromiso, entidad_apta = :apta, motivo_rechazo = :motivo, tipo_documento = :tipo,
                    numero_documento = :numero, fecha_documento = :fechaDoc, fecha_ficha = :ficha, docente_supervisor = :supervisor
                """)
                .param("id", p.practicaId()).param("ruc", p.ruc()).param("razon", p.razonSocial())
                .param("direccion", p.direccion()).param("area", p.area()).param("jefe", p.jefeInmediato())
                .param("inicio", p.fechaInicio()).param("fin", p.fechaFin()).param("trabajo", p.trabajoActual())
                .param("compromiso", p.fechaCompromiso()).param("apta", p.entidadApta()).param("motivo", p.motivoRechazo())
                .param("tipo", p.tipoDocumento() == null ? null : p.tipoDocumento().name())
                .param("numero", p.numeroDocumento()).param("fechaDoc", p.fechaDocumento()).param("ficha", p.fechaFicha())
                .param("supervisor", p.docenteSupervisor())
                .update();
        return p;
    }

    @Override
    public Optional<Plaza> buscar(Long practicaId) {
        return jdbc.sql("SELECT * FROM plaza WHERE practica_id = ?").param(practicaId).query(PlazaRepositorioJdbc::fila).optional();
    }

    @Override
    public List<Plaza> listar() {
        return jdbc.sql("SELECT * FROM plaza ORDER BY practica_id").query(PlazaRepositorioJdbc::fila).list();
    }

    @Override
    public Optional<String> rucDelUsuario(String usuario) {
        return jdbc.sql("SELECT ruc FROM usuario_entidad WHERE usuario = ?").param(usuario).query(String.class).optional();
    }

    @Override
    public List<String> usuariosDeEntidad(String ruc) {
        return jdbc.sql("SELECT usuario FROM usuario_entidad WHERE ruc = ? ORDER BY usuario").param(ruc).query(String.class).list();
    }

    @Override
    public void vincularEntidad(String usuario, String ruc) {
        jdbc.sql("INSERT INTO usuario_entidad (usuario, ruc) VALUES (?, ?) ON CONFLICT (usuario) DO UPDATE SET ruc = EXCLUDED.ruc")
                .params(usuario, ruc).update();
    }

    private static Plaza fila(ResultSet rs, int n) throws SQLException {
        String tipo = rs.getString("tipo_documento");
        return new Plaza(rs.getLong("practica_id"), rs.getString("ruc"), rs.getString("razon_social"), rs.getString("direccion"),
                rs.getString("area"), rs.getString("jefe_inmediato"), rs.getObject("fecha_inicio", LocalDate.class),
                rs.getObject("fecha_fin", LocalDate.class), rs.getBoolean("trabajo_actual"),
                rs.getObject("fecha_compromiso", LocalDate.class), (Boolean) rs.getObject("entidad_apta"),
                rs.getString("motivo_rechazo"), tipo == null ? null : TipoFormalizacion.valueOf(tipo),
                rs.getString("numero_documento"), rs.getObject("fecha_documento", LocalDate.class),
                rs.getObject("fecha_ficha", LocalDate.class), rs.getString("docente_supervisor"));
    }
}
