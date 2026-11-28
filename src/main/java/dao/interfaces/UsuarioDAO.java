package dao.interfaces;

import java.util.List;

import model.RolUsuario;
import model.Usuario;

public interface UsuarioDAO { 
	    Usuario buscarPorId(int idUsuario);
	    Usuario buscarPorUsername(String username);
	    Usuario buscarPorUsernameYPassword(String username, String password);
	    List<Usuario> listarTodos();
	    List<Usuario> listarActivos();
	    List<Usuario> listarPorRol(RolUsuario rol);
	    boolean crear(Usuario usuario);
	    boolean actualizar(Usuario usuario);
	    boolean actualizarPassword(int idUsuario, String newPassword);
	    boolean cambiarEstado(int idUsuario, boolean activo);
	    boolean existeUsername(String username);
}
