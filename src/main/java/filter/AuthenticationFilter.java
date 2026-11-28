package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.RolUsuario;
import model.Usuario;

import java.io.IOException;

/**
 * Servlet Filter implementation class AuthenticationFilter
 */
@WebFilter("/*")
public class AuthenticationFilter extends HttpFilter implements Filter {
       
    /**
     * @see HttpFilter#HttpFilter()
     */
    public AuthenticationFilter() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see Filter#destroy()
	 */
	public void destroy() {
		// TODO Auto-generated method stub
	}

	/**
	 * @see Filter#doFilter(ServletRequest, ServletResponse, FilterChain)
	 */
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		
		String path = httpRequest.getRequestURI();
		String contextPath = httpRequest.getContextPath();
		
		 // Rutas públicas (sin autenticación)
        if (path.equals(contextPath + "/") ||
            path.equals(contextPath + "/login") ||
            path.equals(contextPath + "/logout") ||
            path.startsWith(contextPath + "/assets/") ||
            path.endsWith(".css") ||
            path.endsWith(".js") ||
            path.endsWith(".png") ||
            path.endsWith(".jpg") ||
            path.endsWith(".ico")) {
            chain.doFilter(request, response);
            return;
        }
        
        // Verificar sesión
        HttpSession session = httpRequest.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("usuario") != null);
        
        if (!loggedIn) {
            // No autenticado, redirigir a login
            httpResponse.sendRedirect(contextPath + "/login?mensaje=sesion_expirada");
            return;
        }
     // Usuario autenticado, verificar autorización por rol
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        RolUsuario rol = usuario.getRol();
        
        // Verificar acceso según rol
        if (path.startsWith(contextPath + "/admin/") && rol != RolUsuario.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }
        
        if (path.startsWith(contextPath + "/oficina/") && rol != RolUsuario.OFICINA && rol != RolUsuario.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }
        
        if (path.startsWith(contextPath + "/campo/") && rol != RolUsuario.CAMPO && rol != RolUsuario.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }
        
        if (path.startsWith(contextPath + "/empleado/") && rol != RolUsuario.EMPLEADO && rol != RolUsuario.ADMIN) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }
        
        // Usuario autenticado y autorizado
        chain.doFilter(request, response);
	}

	/**
	 * @see Filter#init(FilterConfig)
	 */
	public void init(FilterConfig fConfig) throws ServletException {
		// TODO Auto-generated method stub
	}

}
