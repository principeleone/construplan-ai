package dao.mysql;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import config.DatabaseConfig;
import dao.interfaces.MetaDAO;
import model.Meta;
import model.Tarea;

public class MetaDAOImpl implements MetaDAO {

	@Override
	public Meta buscarPorId(int idMeta) {
		Meta meta = null;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
		    connection = DatabaseConfig.getConnection();
		    statement = connection.prepareCall("{call sp_buscar_meta_por_id(?)}");
		    statement.setInt(1, idMeta);

		    ResultSet resultSet = statement.executeQuery();
		    while (resultSet.next()) {
		        meta = new Meta();
		        meta.setIdMeta(resultSet.getInt("id_meta"));	        
		        
		        Tarea tarea = new Tarea();
		        tarea.setIdTarea(resultSet.getInt("id_tarea"));
		        tarea.setNombre(resultSet.getString("nombre_tarea"));		
		        tarea.setUnidadMedida(resultSet.getString("unidad_medida"));
		        
		        meta.setTarea(tarea);
		        meta.setCantidad(resultSet.getDouble("cantidad"));
		        meta.setHorasEquivalentes(resultSet.getDouble("horas_equivalentes"));
		    }
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
		    DatabaseConfig.closeConnection(statement);
		    DatabaseConfig.closeConnection(connection);
		}
		
		return meta;
	}

	@Override
	public List<Meta> listarPorTarea(int idTarea) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Meta> listarTodas() {
		System.out.println("listar metas DAO");
		List<Meta> metas = new ArrayList<>();
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
		    connection = DatabaseConfig.getConnection();
		    statement = connection.prepareCall("{call sp_listar_todas_metas()}");

		    ResultSet resultSet = statement.executeQuery();
		    while (resultSet.next()) {
		        Meta meta = new Meta();
		        meta.setIdMeta(resultSet.getInt("id_meta"));	        
		        
		        Tarea tarea = new Tarea();
		        tarea.setIdTarea(resultSet.getInt("id_tarea"));
		        tarea.setNombre(resultSet.getString("nombre_tarea"));		
		        tarea.setUnidadMedida(resultSet.getString("unidad_medida"));
		        
		        meta.setTarea(tarea);
		        meta.setCantidad(resultSet.getDouble("cantidad"));
		        meta.setHorasEquivalentes(resultSet.getDouble("horas_equivalentes"));
		        meta.setLibre(resultSet.getBoolean("es_libre"));
		        
		        metas.add(meta);
		    }
		     
		} catch (Exception e) {
		    e.printStackTrace(System.err);
		} finally {
		    DatabaseConfig.closeConnection(statement);
		    DatabaseConfig.closeConnection(connection);
		}

		System.out.println("Metas: ");
		System.out.println(metas);
		return metas;
		
	}

	@Override
	public boolean crear(Meta meta) {
		boolean creado = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_insertar_meta(?,?,?,?)}");
			statement.setInt(1, meta.getTarea().getIdTarea());
			statement.setDouble(2, meta.getCantidad());
			statement.setDouble(3, meta.getHorasEquivalentes());
			statement.setBoolean(4, meta.isLibre());
			
			int filas = statement.executeUpdate();
			creado = (filas > 0);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		return creado;
	}

	@Override
	public boolean actualizar(Meta meta) {
		boolean actualizado = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_actualizar_meta(?,?,?,?,?)}");
			statement.setInt(1, meta.getIdMeta());
			statement.setInt(2, meta.getTarea().getIdTarea());
			statement.setDouble(3, meta.getCantidad());
			statement.setDouble(4, meta.getHorasEquivalentes());
			statement.setBoolean(5, meta.isLibre());
			
			int filas = statement.executeUpdate();
			actualizado = (filas > 0);
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		return actualizado;
	}

	@Override
	public boolean eliminar(int idMeta) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_eliminar_meta(?)}");
			statement.setInt(1, idMeta);
			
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
