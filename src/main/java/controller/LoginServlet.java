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

/**
 * Servlet implementation class LoginServlet
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private UsuarioService usuarioService;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public LoginServlet() {
		usuarioService = new UsuarioServiceImpl();
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		 HttpSession session = request.getSession(false);
		 
		// Si ya hay sesión activa, redirigir al dashboard correspondiente
        if (session != null && session.getAttribute("usuario") != null) {
        	
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            response.sendRedirect(request.getContextPath() + usuario.getDashboardUrl());
            return;
        }
        
        // Mostrar página de login
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		
		try {
			// Autenticar usuario (validaciones en el service)
			Usuario usuario = usuarioService.autenticar(username, password);
					
			if (usuario != null) {
				// Crear sesión
				HttpSession session = request.getSession(true);
				session.setAttribute("usuario", usuario);
				session.setAttribute("idUsuario", usuario.getIdUsuario());
				session.setAttribute("username", usuario.getUsername());
				session.setAttribute("rol", usuario.getRol());
				session.setAttribute("nombreRol", usuario.getNombreRol());
				 session.setAttribute("empleado", usuario.getEmpleado());
				session.setMaxInactiveInterval(3600); // 1 hora

				// Redirigir según rol
				response.sendRedirect(request.getContextPath() + usuario.getDashboardUrl());
			} else {
				// Credenciales incorrectas
				request.setAttribute("error", "Usuario o contraseña incorrectos");
				request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
			}

		} catch (IllegalArgumentException e) {
			// Error de validación
			request.setAttribute("error", e.getMessage());
			request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
		} catch (IllegalStateException e) {
			// Usuario inactivo u otro error de estado
			request.setAttribute("error", e.getMessage());
			request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
		} catch (Exception e) {
			// Error inesperado
			System.err.println("Error en login: " + e.getMessage());
			e.printStackTrace();
			request.setAttribute("error", "Error del sistema. Intente nuevamente.");
			request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
		}

	}

	

}
