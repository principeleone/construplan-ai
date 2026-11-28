package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.RolUsuario;
import model.Usuario;
import service.UsuarioService;
import service.impl.UsuarioServiceImpl;

import java.io.IOException;
import java.util.List;

/**
 * Servlet implementation class UsuariosServlet
 */
@WebServlet("/admin/usuarios")
public class UsuariosServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private UsuarioService usuarioService;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public UsuariosServlet() {
    	usuarioService = new UsuarioServiceImpl();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
//		if (session == null || session.getAttribute("usuario") == null) {
//			response.sendRedirect(request.getContextPath() + "/login");
//			return;
//		}
		
		
		// Verificar que sea ADMIN
		Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
		if (usuarioSesion.getRol() != RolUsuario.ADMIN) {
			response.sendRedirect(request.getContextPath() + usuarioSesion.getDashboardUrl());
			return;
		}
		

		
		String action = request.getParameter("action");

		try {
            if (action == null || action.equals("list")) {
                listarUsuarios(request, response);
				System.out.println("listar");
            } else if (action.equals("new")) {
                mostrarFormularioCrear(request, response);
                System.out.println("nuevo");
            } else if (action.equals("edit")) {
                mostrarFormularioEditar(request, response);
				System.out.println("editar");
            } else if (action.equals("delete")) {
                eliminarUsuario(request, response);
				System.out.println("eliminar");
            } else if (action.equals("toggle")) {
                toggleEstado(request, response);
				System.out.println("toggle");
            } else {
                listarUsuarios(request, response);
				System.out.println("default");
            }
        } catch (Exception e) {
            System.err.println("Error en UsuariosServlet: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Error al procesar la solicitud");
            listarUsuarios(request, response);
        }
	}

	private void toggleEstado(HttpServletRequest request, HttpServletResponse response) throws IOException {
		int id = Integer.parseInt(request.getParameter("id"));
		
		try {
			Usuario usuario = usuarioService.obtenerPorId(id);
			if (usuario != null) {
				boolean activo = usuarioService.activarDesactivar(id, !usuario.isActivo());
				if (activo) {
					request.getSession().setAttribute("mensaje", "Usuario " + (usuario.isActivo() ? "activado" : "desactivado") + " exitosamente");
				} else {
					request.getSession().setAttribute("error", "No se pudo " + (usuario.isActivo() ? "activar" : "desactivar") + " el usuario");
				}
			} 
		} catch (Exception e) {
			request.getSession().setAttribute("error", e.getMessage());
		}
		response.sendRedirect(request.getContextPath() + "/admin/usuarios");
		
	}

	private void eliminarUsuario(HttpServletRequest request, HttpServletResponse response) throws IOException {
		int id = Integer.parseInt(request.getParameter("id"));
		
		try {
			boolean desactivado = usuarioService.activarDesactivar(id, false);
			
			if (desactivado) {
				request.getSession().setAttribute("mensaje", "Usuario desactivado exitosamente");
			} else {
				request.getSession().setAttribute("error", "No se pudo desactivar el usuario");
			}			
		
		} catch (Exception e) {
			request.getSession().setAttribute("error", e.getMessage());		
		}
		response.sendRedirect(request.getContextPath() + "/admin/usuarios");
	}

	private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    String idParam = request.getParameter("id");
	    if (idParam == null) {
	        response.sendRedirect(request.getContextPath() + "/admin/usuarios");
	        return;
	    }
	    
	    int id;
	    try {
	        id = Integer.parseInt(idParam);
	    } catch (NumberFormatException e) {
	        response.sendRedirect(request.getContextPath() + "/admin/usuarios");
	        return;
	    }
	    
    	Usuario usuario = usuarioService.obtenerPorId(id);
    	
    	if (usuario == null) {
			request.setAttribute("error", "Usuario no encontrado");
			listarUsuarios(request, response);
			return;
		}
    	
		request.setAttribute("usuario", usuario);
		request.setAttribute("action", "update");
		request.getRequestDispatcher("/WEB-INF/views/admin/usuario-form.jsp").forward(request, response);
		
	}

	private void mostrarFormularioCrear(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("action", "create"); 
		request.getRequestDispatcher("/WEB-INF/views/admin/usuario-form.jsp").forward(request, response);
		
	}

	private void listarUsuarios(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<Usuario> usuarios = usuarioService.listarTodos();
		request.setAttribute("usuarios", usuarios);
		request.getRequestDispatcher("/WEB-INF/views/admin/usuarios.jsp").forward(request, response);
		
	}
	
	

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String action = request.getParameter("action");
		
		try {
			if ( action.equals("create")) {
				crearUsuario(request, response);
			} else if (action.equals("update")) {
				actualizarUsuario(request, response);
			} else {
				listarUsuarios(request, response);
			}
		} catch (Exception e) {
			 System.err.println("Error en POST UsuariosServlet: " + e.getMessage());
			e.printStackTrace();
			request.setAttribute("error",  e.getMessage());
			listarUsuarios(request, response);
		}
	}

	private void actualizarUsuario(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 int id = Integer.parseInt(request.getParameter("id"));
	        String username = request.getParameter("username");
	        String rolStr = request.getParameter("rol");
	        boolean activo = request.getParameter("activo") != null;
	        
	        try {
	            Usuario usuario = usuarioService.obtenerPorId(id);
	            if (usuario == null) {
	            	request.setAttribute("error", "Usuario no encontrado");
	                listarUsuarios(request, response);
	                return;
	            }
	            
	            usuario.setUsername(username);
	            usuario.setRol(RolUsuario.valueOf(rolStr));
	            usuario.setActivo(activo);
	            
	            boolean actualizado = usuarioService.actualizarUsuario(usuario);
	            
	            if (actualizado) {
	                request.getSession().setAttribute("mensaje", "Usuario actualizado exitosamente");
	                response.sendRedirect(request.getContextPath() + "/admin/usuarios");
	            } else {
	                request.setAttribute("error", "No se pudo actualizar el usuario");
	                request.setAttribute("usuario", usuario);
	                request.setAttribute("action", "update");
	                request.getRequestDispatcher("/WEB-INF/views/admin/usuario-form.jsp").forward(request, response);
	            }
	        } catch (IllegalArgumentException | IllegalStateException e) {
	        	request.setAttribute("error", e.getMessage());
	        	request.setAttribute("action", "update");
	        	request.getRequestDispatcher("/WEB-INF/views/admin/usuario-form.jsp").forward(request, response);
	        }
		
	}

	private void crearUsuario(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		String rolStr = request.getParameter("rol");
		
		try {
			Usuario usuario = new Usuario();
			usuario.setUsername(username);
			usuario.setPassword(password);
			usuario.setRol(RolUsuario.valueOf(rolStr));
			usuario.setActivo(true);
			
			boolean creado = usuarioService.registrarUsuario(usuario);
			
			if (creado) {
				request.getSession().setAttribute("mensaje", "Usuario creado exitosamente");
				response.sendRedirect(request.getContextPath() + "/admin/usuarios");
			} else {
				request.setAttribute("error", "No se pudo crear el usuario");
				request.setAttribute("usuario", usuario);
				request.setAttribute("action", "create");
				request.getRequestDispatcher("/WEB-INF/views/admin/usuario-form.jsp").forward(request, response);
			}
			
			
		} catch(IllegalArgumentException | IllegalStateException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("action", "create");
			request.getRequestDispatcher("/WEB-INF/views/admin/usuario-form.jsp").forward(request, response);
		}
		
	}

}
