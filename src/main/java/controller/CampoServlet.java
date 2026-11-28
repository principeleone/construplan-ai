package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.RolUsuario;
import model.Usuario;
import service.AsignacionTareaService;
import service.RegistroDiarioService;
import service.TicketService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Servlet implementation class CampoServlet
 */
@WebServlet("/campo/dashboard")
public class CampoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private RegistroDiarioService registroService;
    private TicketService ticketService;
    private AsignacionTareaService asignacionService;
    
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CampoServlet() {
       
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		   HttpSession session = request.getSession();
	        Usuario usuario = (Usuario) session.getAttribute("usuario");
	        
	        if (usuario == null || usuario.getRol() != RolUsuario.CAMPO) {
	            response.sendRedirect(request.getContextPath() + "/login");
	            return;
	        }
	        
	     // Obtener estadísticas
	        LocalDate hoy = LocalDate.now();
	        LocalDate inicioSemana = hoy.with(java.time.DayOfWeek.MONDAY);
	        
	        // Total de registros pendientes de validación
	        int registrosPendientes = 54; //registroService.contarRegistrosPendientes();
	        
	        // Total de tickets abiertos
	        //int ticketsAbiertos = ticketService.contarTicketsAbiertos();
	        
	        // Empleados activos hoy
	        //int empleadosActivos = asignacionService.contarEmpleadosActivosHoy(hoy);
	        
	        // Total de tareas asignadas esta semana
	        //int tareasSemanales = asignacionService.contarTareasEntreFechas(inicioSemana, hoy);
	        
	        // Fecha actual formateada
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy");
	        String fechaActual = hoy.format(formatter);
	        
	        request.setAttribute("fechaActual", fechaActual);
	        request.setAttribute("registrosPendientes", registrosPendientes);
	        //request.setAttribute("ticketsAbiertos", ticketsAbiertos);
	        //request.setAttribute("empleadosActivos", empleadosActivos);
	        //request.setAttribute("tareasSemanales", tareasSemanales);
	        
	        request.getRequestDispatcher("/WEB-INF/views/campo/dashboard.jsp").forward(request, response);
	}

}
