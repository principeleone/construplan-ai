package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Empleado;
import model.RegistroDiario;
import model.RolUsuario;
import model.Usuario;
import service.impl.RegistroDiarioServiceImpl;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet implementation class EmpleadoServlet
 */
@WebServlet("/empleado/dashboard")
public class EmpleadoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final RegistroDiarioServiceImpl registroService = new RegistroDiarioServiceImpl();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public EmpleadoServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 // Verificar sesión
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        // Verificar que sea EMPLEADO o ADMIN
        if (usuario.getRol() != RolUsuario.EMPLEADO && usuario.getRol() != RolUsuario.ADMIN) {
            response.sendRedirect(request.getContextPath() + usuario.getDashboardUrl());
            return;
        }
        
        // ── Datos del empleado desde sesión ───────────────────────────────────
        Empleado empleado = (Empleado) session.getAttribute("empleado");
        int idEmpleado = empleado != null ? empleado.getIdEmpleado() : -1;

        // ── Fecha y semana actual ─────────────────────────────────────────────
        LocalDate hoy = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
       

        // ── Datos reales desde la BD ──────────────────────────────────────────
        double horasSemanales = 0;
        double horasExtras    = 0;
        int    ticketsAbiertos = 0;
        String estadoAsistencia = "SIN_ENTRADA"; // SIN_ENTRADA | EN_TURNO | JORNADA_COMPLETA
        int    idRegistroActivo = -1;
        List<RegistroDiario> ultimosRegistros = new ArrayList<>();

        if (idEmpleado > 0) {
            horasSemanales  = registroService.obtenerTotalHorasSemanales(idEmpleado);
            horasExtras     = registroService.obtenerTotalHorasExtrasSemanales(idEmpleado);

            // Estado de asistencia hoy
            RegistroDiario activo = registroService.obtenerRegistroActivoHoy(idEmpleado, hoy);
            if (activo != null) {
                estadoAsistencia = "EN_TURNO";
                idRegistroActivo = activo.getIdRegistro();
            } else if (registroService.tieneRegistroHoy(idEmpleado, hoy)) {
                estadoAsistencia = "JORNADA_COMPLETA";
            }
            
            ultimosRegistros = registroService.obtenerUltimosRegistros(idEmpleado);

            // Tickets abiertos — implementar cuando exista TicketService
            // ticketsAbiertos = ticketService.contarAbiertos(idEmpleado);
        }
        
        // ── Pasar atributos a la vista ────────────────────────────────────────
        request.setAttribute("fechaActual",       hoy.format(formatter));
        request.setAttribute("horasSemanales",    horasSemanales);
        request.setAttribute("horasExtras",       horasExtras);
        request.setAttribute("ticketsAbiertos",   ticketsAbiertos);
        request.setAttribute("estadoAsistencia",  estadoAsistencia);
        request.setAttribute("idRegistroActivo",  idRegistroActivo);
        request.setAttribute("ultimosRegistros", ultimosRegistros);

        request.getRequestDispatcher("/WEB-INF/views/empleado/dashboard.jsp")
               .forward(request, response);
       
	}

}
