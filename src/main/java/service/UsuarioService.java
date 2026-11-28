package service;

import java.util.List;

import model.Usuario;

public interface UsuarioService {
	
	Usuario autenticar(String username, String password);
    Usuario obtenerPorId(int idUsuario);
    Usuario obtenerPorUsername(String username);
    List<Usuario> listarTodos();
    List<Usuario> listarActivos();
    boolean registrarUsuario(Usuario usuario);
    boolean actualizarUsuario(Usuario usuario);
    boolean cambiarPassword(int idUsuario, String oldPassword, String newPassword);
    boolean activarDesactivar(int idUsuario, boolean activo);
    boolean validarCredenciales(String username, String password);

}
