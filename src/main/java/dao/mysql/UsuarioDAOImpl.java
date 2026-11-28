package dao.mysql;


import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;



import config.DatabaseConfig;
import dao.interfaces.UsuarioDAO;
import model.RolUsuario;
import model.Usuario;


public class UsuarioDAOImpl implements UsuarioDAO {

	@Override
	public Usuario buscarPorId(int idUsuario) {
		Usuario usuario = null;
		Connection connection = null;
		CallableStatement statement = null;
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call  sp_obtener_usuario_por_id (?)}");
			statement.setInt(1, idUsuario);
			
			ResultSet resultSet = statement.executeQuery();
			while (resultSet.next()) {
				usuario = new Usuario();
				usuario.setIdUsuario(resultSet.getInt("id_usuario"));
				usuario.setUsername(resultSet.getString("username"));
				//usuario.setPassword(resultSet.getString("password"));
				usuario.setActivo(resultSet.getBoolean("activo"));
				usuario.setRol(RolUsuario.valueOf(resultSet.getString("rol")));
				
			}
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
	}
		

		return usuario;
	}

	@Override
	public Usuario buscarPorUsername(String username) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Usuario buscarPorUsernameYPassword(String username, String password) {
		Usuario usuario = null;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_buscar_usuario_password(?,?)}");
			statement.setString(1, username);
			statement.setString(2, password);
			
			ResultSet resultSet = statement.executeQuery();
			while (resultSet.next()) {
				usuario = new Usuario();
				usuario.setIdUsuario(resultSet.getInt("id_usuario"));
				usuario.setUsername(resultSet.getString("username"));
				//usuario.setPassword(resultSet.getString("password"));
				usuario.setActivo(resultSet.getBoolean("activo"));
				usuario.setRol(RolUsuario.valueOf(resultSet.getString("rol")));
				
			}
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
	}
		

		return usuario;
	}

	@Override
	public List<Usuario> listarTodos() {
		List<Usuario> usuarios = new ArrayList<>();
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_listar_todos_usuarios()}");
			
			ResultSet resultSet = statement.executeQuery();
			while (resultSet.next()) {
			
				Usuario usuario = new Usuario();
				usuario.setIdUsuario(resultSet.getInt("id_usuario"));
				usuario.setUsername(resultSet.getString("username"));
				//usuario.setPassword(resultSet.getString("password"));
				usuario.setActivo(resultSet.getBoolean("activo"));
				usuario.setRol(RolUsuario.valueOf(resultSet.getString("rol")));
				usuarios.add(usuario);
			}
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		System.out.println("Usuarios: ");
		System.out.println(usuarios);
		return usuarios;
	}

	@Override
	public List<Usuario> listarActivos() {
		List<Usuario> usuarios = new ArrayList<>();
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_listar_usuarios_activos()}");
			
			ResultSet resultSet = statement.executeQuery();
			while (resultSet.next()) {
				Usuario usuario = new Usuario();
				usuario.setIdUsuario(resultSet.getInt("id_usuario"));
				usuario.setUsername(resultSet.getString("username"));
				//usuario.setPassword(resultSet.getString("password"));
				usuario.setActivo(resultSet.getBoolean("activo"));
				usuario.setRol(RolUsuario.valueOf(resultSet.getString("rol")));
				usuarios.add(usuario);
			}
		} catch (Exception e) {
			e.printStackTrace(System.err);
		} finally {
			DatabaseConfig.closeConnection(statement);
			DatabaseConfig.closeConnection(connection);
		}
		
		return usuarios;
	}

	@Override
	public boolean crear(Usuario usuario) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_insertar_usuario(?,?,?,?)}");
			statement.setString(1, usuario.getUsername());
			statement.setString(2, usuario.getPassword());
			statement.setString(3, usuario.getRol().toString());
			statement.setBoolean(4, usuario.isActivo());
			
			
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
	public boolean actualizar(Usuario usuario) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_actualizar_usuario(?,?,?,?)}");
			statement.setInt(1, usuario.getIdUsuario());
			statement.setString(2, usuario.getUsername());
			statement.setString(3, usuario.getRol().toString());
			statement.setBoolean(4, usuario.isActivo());
			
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
	public boolean actualizarPassword(int idUsuario, String newPassword) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean cambiarEstado(int idUsuario, boolean activo) {
		boolean result = false;
		Connection connection = null;
		CallableStatement statement = null;
		
		try {
			connection = DatabaseConfig.getConnection();
			statement = connection.prepareCall("{call sp_cambiar_estado_usuario(?,?)}");
			statement.setInt(1, idUsuario);
			statement.setBoolean(2, activo);
			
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
	public boolean existeUsername(String username) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public List<Usuario> listarPorRol(RolUsuario rol) {
		// TODO Auto-generated method stub
		return null;
	}

	
	

}
