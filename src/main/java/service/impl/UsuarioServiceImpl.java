package service.impl;

import java.util.List;

import dao.factory.DAOFactory;
import dao.interfaces.EmpleadoDAO;
import dao.interfaces.UsuarioDAO;
import dao.mysql.UsuarioDAOImpl;
import model.Usuario;
import service.UsuarioService;

public class UsuarioServiceImpl implements UsuarioService {
	private final DAOFactory daoFactory;
	private final UsuarioDAO usuarioDAO;
	private final EmpleadoDAO empleadoDAO;
	
	public UsuarioServiceImpl() {
		this.daoFactory = DAOFactory.getFactory(DAOFactory.MYSQL);
		this.usuarioDAO = daoFactory.getUsuarioDAO();
		this.empleadoDAO = daoFactory.getEmpleadoDAO();
	}


	@Override
	public Usuario autenticar(String username, String password) {
		
		if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no puede estar vacío");
        }
		if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
		
		Usuario usuario = usuarioDAO.buscarPorUsernameYPassword(username.trim(), password);
		if (usuario == null) {
			return null;
		}
		
		if (!usuario.isActivo()) {
			  throw new IllegalStateException("El usuario está inactivo");
		}	
		
		 if (usuario.getRol() == model.RolUsuario.EMPLEADO) {

		        model.Empleado empleado = empleadoDAO.findByUsuarioId(usuario.getIdUsuario());

		        if (empleado == null) {
		            throw new IllegalStateException("No existe empleado asociado al usuario");
		        }

		        usuario.setEmpleado(empleado);
		    }
		 
		return usuario;
	}

	@Override
	public Usuario obtenerPorId(int idUsuario) {
		  if (idUsuario <= 0) {
	            throw new IllegalArgumentException("ID de usuario inválido");
	        }
	        return usuarioDAO.buscarPorId(idUsuario);
	}

	@Override
	public Usuario obtenerPorUsername(String username) {
		  if (username == null || username.trim().isEmpty()) {
	            throw new IllegalArgumentException("El usuario no puede estar vacío");
	        }
	        return usuarioDAO.buscarPorUsername(username.trim());
	}

	@Override
	public List<Usuario> listarTodos() {
		  return usuarioDAO.listarTodos();
	}

	@Override
	public List<Usuario> listarActivos() {
		  return usuarioDAO.listarActivos();
	}

	@Override
	public boolean registrarUsuario(Usuario usuario) {
		// Validaciones
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        
        if (usuario.getUsername() == null || usuario.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es requerido");
        }
        
        if (usuario.getUsername().length() < 4) {
            throw new IllegalArgumentException("El usuario debe tener al menos 4 caracteres");
        }
        
        if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es requerida");
        }
        
        if (usuario.getPassword().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        
        if (usuario.getRol() == null) {
            throw new IllegalArgumentException("El rol es requerido");
        }
        
        // Verificar si el username ya existe
        if (usuarioDAO.existeUsername(usuario.getUsername())) {
            throw new IllegalStateException("El nombre de usuario ya existe");
        }
        
        // Hashear password antes de guardar (por implementar)
        // usuario.setPassword(PasswordUtil.hashPassword(usuario.getPassword()));
        
        return usuarioDAO.crear(usuario);
	}

	@Override
	public boolean actualizarUsuario(Usuario usuario) {
		 if (usuario == null || usuario.getIdUsuario() <= 0) {
	            throw new IllegalArgumentException("Usuario inválido");
	        }
	        
	        // Verificar que el usuario existe
	        Usuario usuarioExistente = usuarioDAO.buscarPorId(usuario.getIdUsuario());
	        if (usuarioExistente == null) {
	            throw new IllegalStateException("El usuario no existe");
	        }
	        
	        return usuarioDAO.actualizar(usuario);
	}

	@Override
	public boolean cambiarPassword(int idUsuario, String oldPassword, String newPassword) {
		  // Validaciones
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("ID de usuario inválido");
        }
        
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres");
        }
        
        // Verificar usuario y password actual
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) {
            throw new IllegalStateException("Usuario no encontrado");
        }
        
        // Por ahora sin hash, luego usar PasswordUtil
        // if (!PasswordUtil.verificarPassword(oldPassword, usuario.getPassword())) {
        //     throw new IllegalStateException("La contraseña actual es incorrecta");
        // }
        
        // Hashear nueva password
        // String hashedPassword = PasswordUtil.hashPassword(newPassword);
        
        return usuarioDAO.actualizarPassword(idUsuario, newPassword);
	}

	@Override
	public boolean activarDesactivar(int idUsuario, boolean activo) {
		   if (idUsuario <= 0) {
	            throw new IllegalArgumentException("ID de usuario inválido");
	        }
	        
	        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
	        if (usuario == null) {
	            throw new IllegalStateException("Usuario no encontrado");
	        }
	        
	        return usuarioDAO.cambiarEstado(idUsuario, activo);
	}

	@Override
	public boolean validarCredenciales(String username, String password) {
		  try {
	            Usuario usuario = autenticar(username, password);
	            return usuario != null;
	        } catch (Exception e) {
	            return false;
	        }
	}

	

}
