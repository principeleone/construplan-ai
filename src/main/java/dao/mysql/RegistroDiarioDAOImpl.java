package dao.mysql;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import config.DatabaseConfig;
import dao.interfaces.RegistroDiarioDAO;
import model.AsignacionTarea;
import model.Empleado;
import model.EstadoRegistro;
import model.Modalidad;
import model.RegistroDiario;

public class RegistroDiarioDAOImpl implements RegistroDiarioDAO {
	 // ─── Mapeo base ResultSet → RegistroDiario ─────────────────────────────────
    private RegistroDiario mapear(ResultSet rs) throws SQLException {
        RegistroDiario r = new RegistroDiario();
        r.setIdRegistro(rs.getInt("id_registro"));

        AsignacionTarea asignacion = new AsignacionTarea();
        asignacion.setIdAsignacion(rs.getInt("id_asignacion"));
        r.setAsignacion(asignacion);

        Time horaInicio = rs.getTime("hora_inicio");
        if (horaInicio != null) r.setHoraInicio(horaInicio.toLocalTime());

        Time horaFin = rs.getTime("hora_fin");
        if (horaFin != null) r.setHoraFin(horaFin.toLocalTime());

        r.setProduccionReal(rs.getDouble("produccion_real"));
        r.setHorasBase(rs.getDouble("horas_base"));
        r.setHorasExtra(rs.getDouble("horas_extra"));
        r.setJornadaBaseDia(rs.getDouble("jornada_base_dia"));

        String estado = rs.getString("estado");
        if (estado != null) r.setEstado(EstadoRegistro.valueOf(estado));

        // Campos extra que algunos SPs incluyen en el SELECT
        try {
            String modalidad = rs.getString("modalidad");
            if (modalidad != null) {
                asignacion.setModalidad(Modalidad.valueOf(modalidad));
            }
            Time horaMeta = rs.getTime("hora_meta_completada");
            if (horaMeta != null) {
                asignacion.setHoraMetaCompletada(horaMeta.toLocalTime());
            }
        } catch (SQLException ignored) {
            // Columnas opcionales: no todos los SPs las devuelven
        }

        r.setAsignacion(asignacion);
        return r;
    }
    
    // ─── findById → sp_registro_buscar_por_id ──────────────────────────────────
    @Override
    public RegistroDiario findById(int idRegistro) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_buscar_por_id(?)")) {

            cs.setInt(1, idRegistro);
            ResultSet rs = cs.executeQuery();
            if (rs.next()) return mapear(rs);

        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ─── findByAsignacion → sp_registro_buscar_por_asignacion ──────────────────
    @Override
    public RegistroDiario findByAsignacion(int idAsignacion) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_buscar_por_asignacion(?)")) {

            cs.setInt(1, idAsignacion);
            ResultSet rs = cs.executeQuery();
            if (rs.next()) return mapear(rs);

        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ─── findByEmpleadoAndRango → sp_registro_listar_por_empleado_rango ─────────
    @Override
    public List<RegistroDiario> findByEmpleadoAndRango(int idEmpleado,
                                                        LocalDate fechaInicio,
                                                        LocalDate fechaFin) {
        List<RegistroDiario> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_listar_por_empleado_rango(?, ?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(fechaInicio));
            cs.setDate(3, Date.valueOf(fechaFin));
            ResultSet rs = cs.executeQuery();
            while (rs.next()) lista.add(mapear(rs));

        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // ─── findPendientesByProyecto → sp_registro_pendientes_por_proyecto ─────────
    @Override
    public List<RegistroDiario> findPendientesByProyecto(int idProyecto) {
        List<RegistroDiario> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_pendientes_por_proyecto(?)")) {

            cs.setInt(1, idProyecto);
            ResultSet rs = cs.executeQuery();
            while (rs.next()) lista.add(mapear(rs));

        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // ─── save → sp_registro_insertar ───────────────────────────────────────────
    @Override
    public void save(RegistroDiario registro) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_insertar(?, ?, ?, ?)")) {

            cs.setInt(1, registro.getAsignacion().getIdAsignacion());
            cs.setTime(2, registro.getHoraInicio() != null
                    ? Time.valueOf(registro.getHoraInicio()) : null);
            cs.setDouble(3, registro.getJornadaBaseDia());
            cs.registerOutParameter(4, Types.INTEGER);

            cs.execute();
            registro.setIdRegistro(cs.getInt(4));

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── update: delega en SPs específicos según estado del objeto ──────────────
    @Override
    public void update(RegistroDiario registro) {
        if (registro.getHoraFin() != null) {
            marcarHoraFin(registro.getIdRegistro(), registro.getHoraFin());
        }
        if (registro.getEstado() != null) {
            updateEstado(registro.getIdRegistro(), registro.getEstado().name());
        }
    }

    // ─── sp_registro_salida (modalidad JORNAL) ──────────────────────────────────
    public void registrarSalida(RegistroDiario registro, double jornadaBase) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_salida(?, ?, ?, ?, ?)")) {

            cs.setInt(1, registro.getIdRegistro());
            cs.setTime(2, Time.valueOf(registro.getHoraFin()));
            cs.setDouble(3, jornadaBase);
            cs.registerOutParameter(4, Types.DECIMAL); // p_horas_base OUT
            cs.registerOutParameter(5, Types.DECIMAL); // p_horas_extra OUT

            cs.execute();
            registro.setHorasBase(cs.getDouble(4));
            registro.setHorasExtra(cs.getDouble(5));

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── sp_registro_completar_tarea (modalidad TAREA) ──────────────────────────
    public void completarTarea(RegistroDiario registro,
                                int idAsignacion,
                                LocalTime horaMeta,
                                double jornadaBase) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_completar_tarea(?, ?, ?, ?, ?, ?)")) {

            cs.setInt(1, registro.getIdRegistro());
            cs.setInt(2, idAsignacion);
            cs.setTime(3, Time.valueOf(horaMeta));
            cs.setDouble(4, jornadaBase);
            cs.registerOutParameter(5, Types.DECIMAL); // p_horas_base OUT
            cs.registerOutParameter(6, Types.DECIMAL); // p_horas_extra OUT

            cs.execute();
            registro.setHorasBase(cs.getDouble(5));
            registro.setHorasExtra(cs.getDouble(6));

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── sp_registro_marcar_hora_fin ────────────────────────────────────────────
    public void marcarHoraFin(int idRegistro, LocalTime horaFin) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_marcar_hora_fin(?, ?)")) {

            cs.setInt(1, idRegistro);
            cs.setTime(2, Time.valueOf(horaFin));
            cs.execute();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── updateEstado → sp_registro_actualizar_estado ──────────────────────────
    @Override
    public void updateEstado(int idRegistro, String estado) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_actualizar_estado(?, ?)")) {

            cs.setInt(1, idRegistro);
            cs.setString(2, estado);
            cs.execute();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── updateProduccion → sp_registro_actualizar_produccion ──────────────────
    public void updateProduccion(int idRegistro, double produccionReal) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_actualizar_produccion(?, ?)")) {

            cs.setInt(1, idRegistro);
            cs.setDouble(2, produccionReal);
            cs.execute();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ─── findRegistroActivoHoy → sp_registro_activo_hoy ────────────────────────
    public RegistroDiario findRegistroActivoHoy(int idEmpleado, LocalDate fecha) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_activo_hoy(?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(fecha));
            ResultSet rs = cs.executeQuery();
            if (rs.next()) return mapear(rs);

        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ─── existeRegistroEnFecha → sp_registro_existe_hoy ────────────────────────
    public boolean existeRegistroEnFecha(int idEmpleado, LocalDate fecha) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_registro_existe_hoy(?, ?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(fecha));
            cs.registerOutParameter(3, Types.BOOLEAN);
            cs.execute();
            return cs.getBoolean(3);

        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ─── sumHorasBase → sp_registro_sum_horas_base ─────────────────────────────
    public double sumHorasBase(int idEmpleado, LocalDate inicio, LocalDate fin) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_sum_horas_base(?, ?, ?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(inicio));
            cs.setDate(3, Date.valueOf(fin));
            cs.registerOutParameter(4, Types.DECIMAL);
            cs.execute();
            return cs.getDouble(4);

        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ─── sumHorasExtra → sp_registro_sum_horas_extra ───────────────────────────
    public double sumHorasExtra(int idEmpleado, LocalDate inicio, LocalDate fin) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_registro_sum_horas_extra(?, ?, ?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(inicio));
            cs.setDate(3, Date.valueOf(fin));
            cs.registerOutParameter(4, Types.DECIMAL);
            cs.execute();
            return cs.getDouble(4);

        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ─── Jornada del día → sp_jornada_obtener ──────────────────────────────────
    public double obtenerJornadaDia(int idEmpleado, LocalDate fecha) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall("CALL sp_jornada_obtener(?, ?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(fecha));
            cs.registerOutParameter(3, Types.DECIMAL);
            cs.execute();
            return cs.getDouble(3);

        } catch (SQLException e) { e.printStackTrace(); }
        return 8.50; // fallback LV
    }

    // ─── Asignación activa → sp_asignacion_activa_por_fecha ────────────────────
    // Devuelve un arreglo [idAsignacion, modalidad] o null si no hay asignación
    public Object[] findAsignacionActivaHoy(int idEmpleado, LocalDate fecha) {
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(
                     "CALL sp_asignacion_activa_por_fecha(?, ?, ?, ?)")) {

            cs.setInt(1, idEmpleado);
            cs.setDate(2, Date.valueOf(fecha));
            cs.registerOutParameter(3, Types.INTEGER);  // p_id_asignacion OUT
            cs.registerOutParameter(4, Types.VARCHAR);  // p_modalidad OUT

            cs.execute();

            int id = cs.getInt(3);
            if (cs.wasNull()) return null;

            String modalidad = cs.getString(4);
            return new Object[]{id, modalidad};

        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

	@Override
	public List<RegistroDiario> findLastByEmpleado(int idEmpleado, int limite) {
		List<RegistroDiario> lista = new ArrayList<>();

	    try (Connection con = DatabaseConfig.getConnection();
	         CallableStatement cs = con.prepareCall("CALL sp_ultimos_registros_por_empleado(?, ?)")) {

	        cs.setInt(1, idEmpleado);
	        cs.setInt(2, limite);

	        ResultSet rs = cs.executeQuery();

	        while (rs.next()) {
	            lista.add(mapear(rs));
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return lista;
	}
}
