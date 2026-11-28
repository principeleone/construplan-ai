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
 * Servlet implementation class AdminServlet
 */
@WebServlet("/admin/dashboard")
public class AdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private UsuarioService usuarioService;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AdminServlet() {
       usuarioService = new UsuarioServiceImpl();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 HttpSession session = request.getSession(false);
	        
	        // Verificar que hay sesión activa
	        if (session == null || session.getAttribute("usuario") == null) {
	            response.sendRedirect(request.getContextPath() + "/login");
	            return;
	        }
	        
	        Usuario usuario = (Usuario) session.getAttribute("usuario");
	        
	        // Verificar que sea ADMIN
	        if (usuario.getRol() != RolUsuario.ADMIN) {
	        	response.sendRedirect(request.getContextPath() + usuario.getDashboardUrl());
	            return;
	        }
	        
	        // Obtener estadísticas para el dashboard
	        try {
	            List<Usuario> usuarios = usuarioService.listarTodos();
	            List<Usuario> usuariosActivos = usuarioService.listarActivos();
	            
	            // Contar por rol
	            long countEmpleados = usuarios.stream()
	                .filter(u -> u.getRol() == RolUsuario.EMPLEADO).count();
	            long countCampo = usuarios.stream()
	                .filter(u -> u.getRol() == RolUsuario.CAMPO).count();
	            long countOficina = usuarios.stream()
	                .filter(u -> u.getRol() == RolUsuario.OFICINA).count();
	            long countAdmin = usuarios.stream()
	                .filter(u -> u.getRol() == RolUsuario.ADMIN).count();
	            
	            // Enviar datos al JSP
	            request.setAttribute("totalUsuarios", usuarios.size());
	            request.setAttribute("usuariosActivos", usuariosActivos.size());
	            request.setAttribute("usuariosInactivos", usuarios.size() - usuariosActivos.size());
	            request.setAttribute("countEmpleados", countEmpleados);
	            request.setAttribute("countCampo", countCampo);
	            request.setAttribute("countOficina", countOficina);
	            request.setAttribute("countAdmin", countAdmin);
	            request.setAttribute("usuarios", usuarios);
	            
	            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
	            
	        } catch (Exception e) {
	            System.err.println("Error en AdminServlet: " + e.getMessage());
	            e.printStackTrace();
	            request.setAttribute("error", "Error al cargar el dashboard");
	            request.getRequestDispatcher("/WEB-INF/views/error/500.jsp").forward(request, response);
	        }
	}

}
