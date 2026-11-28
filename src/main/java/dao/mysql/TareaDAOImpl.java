package dao.mysql;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import config.DatabaseConfig;
import model.RolUsuario;
import model.Tarea;
import model.Usuario;

public class TareaDAOImpl implements dao.interfaces.TareaDAO {

	@Override
	public Tarea buscarPorId(int idTarea) {
		Tarea tarea = null;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
		    connection = DatabaseConfig.getConnection();
		    statement = connection.prepareCall("{call sp_buscar_tarea_por_id(?)}");
		    statement.setInt(1, idTarea);

		    ResultSet resultSet = statement.executeQuery();
		    while (resultSet.next()) {
		        tarea = new Tarea();
		        tarea.setIdTarea(resultSet.getInt("id_tarea"));
		        tarea.setNombre(resultSet.getString("nombre"));
		        tarea.setDescripcion(resultSet.getString("descripcion"));
		        tarea.setUnidadMedida(resultSet.getString("unidad_medida"));
		    }
		} catch (Exception e) {
			e.printStackTrace(System.err);
			
		} finally {
		    DatabaseConfig.closeConnection(statement);
		    DatabaseConfig.closeConnection(connection);
		}
		return tarea;		
				
	}
		

	

	@Override
	public List<Tarea> listarTodos() {
		List<Tarea> tareas = new ArrayList<>();
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
		    connection = DatabaseConfig.getConnection();
		    statement = connection.prepareCall("{call sp_listar_todas_tareas()}");

		    ResultSet resultSet = statement.executeQuery();
		    while (resultSet.next()) {
		        Tarea tarea = new Tarea();
		        tarea.setIdTarea(resultSet.getInt("id_tarea"));
		        tarea.setNombre(resultSet.getString("nombre"));
		        tarea.setDescripcion(resultSet.getString("descripcion"));
		        tarea.setUnidadMedida(resultSet.getString("unidad_medida"));

		        tareas.add(tarea);
		    }
		} catch (Exception e) {
		    e.printStackTrace(System.err);
		} finally {
		    DatabaseConfig.closeConnection(statement);
		    DatabaseConfig.closeConnection(connection);
		}

		System.out.println("Tareas: ");
		System.out.println(tareas);
		return tareas;

		
	}

	@Override
	public List<Tarea> listarActivos() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean crear(Tarea tarea) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_insertar_tarea(?,?,?)}");
			statement.setString(1, tarea.getNombre());
			statement.setString(2, tarea.getDescripcion());
			statement.setString(3, tarea.getUnidadMedida());
			
			 int filas = statement.executeUpdate();
		        result = (filas > 0);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		
		return result;
	}

	@Override
	public boolean actualizar(Tarea tarea) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_actualizar_tarea(?,?,?,?)}");
			statement.setInt(1, tarea.getIdTarea());
			statement.setString(2, tarea.getNombre());
			statement.setString(3, tarea.getDescripcion());
			statement.setString(4, tarea.getUnidadMedida());
			
			 int filas = statement.executeUpdate();
		        result = (filas > 0);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		
		return result;
	}

	@Override
	public boolean eliminar(int idTarea) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_eliminar_tarea(?)}");
			statement.setInt(1, idTarea);
			
			 int filas = statement.executeUpdate();
		        result = (filas > 0);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		
		return result;
	}

}
