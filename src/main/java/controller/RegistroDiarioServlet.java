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
import java.io.PrintWriter;

/**
 * Servlet implementation class RegistroDiarioServlet
 */
@WebServlet("/empleado/asistencia")
public class RegistroDiarioServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private final RegistroDiarioServiceImpl service = new RegistroDiarioServiceImpl();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public RegistroDiarioServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	
		 Empleado empleado = validarSesion(request, response);
	        if (empleado == null) return;

	        String estado = service.obtenerEstadoAsistencia(empleado.getIdEmpleado());

	        RegistroDiario activo = service.obtenerRegistroActivoHoy(empleado.getIdEmpleado());
	        String horaEntrada = activo != null && activo.getHoraInicio() != null
	                ? activo.getHoraInicio().toString() : null;
	        String horaMeta = activo != null
	                && activo.getAsignacion().getHoraMetaCompletada() != null
	                ? activo.getAsignacion().getHoraMetaCompletada().toString() : null;
	        int idRegistro = activo != null ? activo.getIdRegistro() : -1;

	        String json = String.format(
	                "{\"estado\":\"%s\",\"idRegistro\":%d,\"horaEntrada\":%s,\"horaMeta\":%s}",
	                estado,
	                idRegistro,
	                horaEntrada != null ? "\"" + horaEntrada + "\"" : "null",
	                horaMeta    != null ? "\"" + horaMeta    + "\"" : "null"
	        );

	        responderJson(response, HttpServletResponse.SC_OK, json);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 Empleado empleado = validarSesion(request, response);
	        if (empleado == null) return;

	        String accion = request.getParameter("accion");
	        if (accion == null) accion = "";

	        switch (accion.toLowerCase()) {
	            case "entrada"         -> procesarEntrada(response, empleado.getIdEmpleado());
	            case "salida"          -> procesarSalida(response, empleado.getIdEmpleado());
	            case "completar-tarea" -> procesarCompletarTarea(response, empleado.getIdEmpleado());
	            default -> responderJson(response, HttpServletResponse.SC_BAD_REQUEST,
	                    "{\"ok\":false,\"mensaje\":\"Acción no reconocida\"}");
	        }
	}
	
	// ─── Entrada ──────────────────────────────────────────────────────────────
    private void procesarEntrada(HttpServletResponse response, int idEmpleado)
            throws IOException {
        try {
            RegistroDiario nuevo = service.registrarEntrada(idEmpleado);
            responderJson(response, HttpServletResponse.SC_OK, String.format(
                    "{\"ok\":true,\"mensaje\":\"Entrada registrada\"," +
                    "\"hora\":\"%s\",\"idRegistro\":%d,\"modalidad\":\"%s\",\"jornada\":%.2f}",
                    nuevo.getHoraInicio(),
                    nuevo.getIdRegistro(),
                    nuevo.getAsignacion().getModalidad().name(),
                    nuevo.getJornadaBaseDia()));
        } catch (IllegalStateException e) {
            responderJson(response, HttpServletResponse.SC_CONFLICT,
                    "{\"ok\":false,\"mensaje\":\"" + e.getMessage() + "\"}");
        }
    }

    // ─── Salida ───────────────────────────────────────────────────────────────
    private void procesarSalida(HttpServletResponse response, int idEmpleado)
            throws IOException {
        try {
            RegistroDiario cerrado = service.registrarSalida(idEmpleado);
            responderJson(response, HttpServletResponse.SC_OK, String.format(
                    "{\"ok\":true,\"mensaje\":\"Salida registrada\"," +
                    "\"hora\":\"%s\",\"horasBase\":%.2f,\"horasExtra\":%.2f}",
                    cerrado.getHoraFin(),
                    cerrado.getHorasBase(),
                    cerrado.getHorasExtra()));
        } catch (IllegalStateException e) {
            responderJson(response, HttpServletResponse.SC_CONFLICT,
                    "{\"ok\":false,\"mensaje\":\"" + e.getMessage() + "\"}");
        }
    }

    // ─── Completar tarea ──────────────────────────────────────────────────────
    private void procesarCompletarTarea(HttpServletResponse response, int idEmpleado)
            throws IOException {
        try {
            RegistroDiario r = service.completarTarea(idEmpleado);
            responderJson(response, HttpServletResponse.SC_OK, String.format(
                    "{\"ok\":true,\"mensaje\":\"¡Tarea completada! Ya puedes registrar salida.\"," +
                    "\"horaMeta\":\"%s\",\"horasBase\":%.2f,\"horasExtra\":%.2f}",
                    r.getAsignacion().getHoraMetaCompletada(),
                    r.getHorasBase(),
                    r.getHorasExtra()));
        } catch (IllegalStateException e) {
            responderJson(response, HttpServletResponse.SC_CONFLICT,
                    "{\"ok\":false,\"mensaje\":\"" + e.getMessage() + "\"}");
        }
    }
	// ─── Helpers ─────────────────────────────────────────────────────────────
    private Empleado validarSesion(HttpServletRequest request,
                                    HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            responderJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "{\"error\":\"Sesión no iniciada\"}");
            return null;
        }
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null ||
            (usuario.getRol() != RolUsuario.EMPLEADO && usuario.getRol() != RolUsuario.ADMIN)) {
            responderJson(response, HttpServletResponse.SC_FORBIDDEN,
                    "{\"error\":\"Sin permisos\"}");
            return null;
        }
        Empleado empleado = (Empleado) session.getAttribute("empleado");
        if (empleado == null) {
            responderJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"error\":\"Empleado no encontrado en sesión\"}");
            return null;
        }
        return empleado;
    }

    private void responderJson(HttpServletResponse response, int status, String json)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.print(json);
        }
    }
}
