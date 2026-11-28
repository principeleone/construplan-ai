package dao.mysql;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import config.DatabaseConfig;
import dao.interfaces.EmpleadoDAO;
import model.Empleado;
import model.Usuario;

public class EmpleadoDAOImpl implements EmpleadoDAO {

    
    // ══════════════════════════════════════════════════════════════════════════
    // MAPEO ResultSet → Empleado
    // ══════════════════════════════════════════════════════════════════════════
    
    private Empleado mapear(ResultSet rs) throws SQLException {
        Empleado empleado = new Empleado();
        empleado.setIdEmpleado(rs.getInt("id_empleado"));
        
        int idUsuario = rs.getInt("id_usuario");
        if (!rs.wasNull()) {
           // empleado.setIdUsuario(idUsuario);
        }
        
        empleado.setNombres(rs.getString("nombres"));
        empleado.setApellidos(rs.getString("apellidos"));
        empleado.setDni(rs.getString("dni"));
        empleado.setCategoria(rs.getString("categoria"));
        empleado.setDireccion(rs.getString("direccion"));
        empleado.setTelefono(rs.getString("telefono"));
        empleado.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
        empleado.setBanco(rs.getString("banco"));
        empleado.setCuentaBancaria(rs.getString("cuenta_bancaria"));
        empleado.setActivo(rs.getBoolean("activo"));
        empleado.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        
        return empleado;
    }
    
    // ══════════════════════════════════════════════════════════════════════════
    // CRUD BÁSICO
    // ══════════════════════════════════════════════════════════════════════════
    
    
	@Override
	public Empleado findById(int idEmpleado) {
		Empleado empleado = null;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_buscar_empleado(?)}");
			statement.setInt(1, idEmpleado);
			
			ResultSet resultSet = statement.executeQuery();
			while (resultSet.next()) {
				empleado = new Empleado();
				empleado.setIdEmpleado(resultSet.getInt("id_empleado"));
				empleado.getUsuario().setUsername(resultSet.getString("username"));
				empleado.getUsuario().setPassword(resultSet.getString("password"));
			}
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		
		return empleado;		
	}

	@Override
	public Empleado findByUsuarioId(int idUsuario) {
		 Empleado empleado = null;
		    Connection connection = null;
		    CallableStatement statement = null;
		    ResultSet resultSet = null;

		    try {
		        connection = DatabaseConfig.getConnection();
		        statement = connection.prepareCall("{call sp_buscar_empleado_por_usuario(?)}");
		        statement.setInt(1, idUsuario);

		        resultSet = statement.executeQuery();

		        if (resultSet.next()) {

		            empleado = new Empleado();
		            empleado.setIdEmpleado(resultSet.getInt("id_empleado"));
		            empleado.setNombres(resultSet.getString("nombres"));
		            empleado.setApellidos(resultSet.getString("apellidos"));
		            empleado.setDni(resultSet.getString("dni"));
		            empleado.setCategoria(resultSet.getString("categoria"));
		            empleado.setActivo(resultSet.getBoolean("activo"));

		            // 🔥 Crear Usuario asociado
		            Usuario usuario = new Usuario();
		            usuario.setIdUsuario(idUsuario);
		            usuario.setUsername(resultSet.getString("username"));
		            usuario.setPassword(resultSet.getString("password"));

		            empleado.setUsuario(usuario);
		        }

		    } catch (Exception e) {
		        e.printStackTrace(System.err);
		    } finally {
		        DatabaseConfig.closeConnection(resultSet);
		        DatabaseConfig.closeConnection(statement);
		        DatabaseConfig.closeConnection(connection);
		    }

		    return empleado;
	}

	@Override
	public List<Empleado> findAllActivos() {
		List<Empleado> empleados = null;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_listar_empleados_activos()}");
			
			ResultSet resultSet = statement.executeQuery();
			while (resultSet.next()) {
				Empleado empleado = new Empleado();
				empleado.setIdEmpleado(resultSet.getInt("id_empleado"));
				empleado.getUsuario().setUsername(resultSet.getString("username"));
				empleado.getUsuario().setPassword(resultSet.getString("password"));
				empleados.add(empleado);
			}
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		return empleados;
	}

	@Override
	public boolean save(Empleado empleado) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_insertar_empleado(?,?)}");
			statement.setString(1, empleado.getUsuario().getUsername());
			statement.setString(2, empleado.getUsuario().getPassword());
			
			result = statement.execute();
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		return result;

	}

	@Override
	public boolean update(Empleado empleado) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_actualizar_empleado(?,?)}");
			statement.setInt(1, empleado.getIdEmpleado());
			statement.setString(2, empleado.getUsuario().getPassword());
			
			result = statement.execute();
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		return result;

	}

	@Override
	public boolean changeEstado(int idEmpleado, boolean activo) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_cambiar_estado_empleado(?,?)}");
			statement.setInt(1, idEmpleado);
			statement.setBoolean(2, activo);
			
			result = statement.execute();
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		return result;

	}

}
