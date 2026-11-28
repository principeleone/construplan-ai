package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Empleado;
import model.RegistroDiario;
import model.Usuario;
import service.impl.RegistroDiarioServiceImpl;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet implementation class RegistroAsistenciaServlet
 */
@WebServlet("/empleado/registro-asistencia")
public class RegistroAsistenciaServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
     private final RegistroDiarioServiceImpl registroService = new RegistroDiarioServiceImpl();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Verificar sesión
        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null)
                ? (Usuario) session.getAttribute("usuario")
                : null;
        if (usuario == null || usuario.getEmpleado() == null) {
            out.print("{\"success\": false, \"message\": \"Sesión expirada\"}");
            return;
        }
        int idEmpleado = usuario.getEmpleado().getIdEmpleado();
        
        String accion = request.getParameter("accion");
        
        try {
            switch (accion) {
                case "entrada":
                    RegistroDiario entrada = registroService.registrarEntrada(idEmpleado);
                    out.print("{\"success\": true, \"message\": \"Entrada registrada exitosamente\", \"hora\": \"" 
                            + entrada.getHoraInicio() + "\"}");
                    break;
                    
                case "salida":
                    RegistroDiario salida = registroService.registrarSalida(idEmpleado);
                    out.print("{\"success\": true, \"message\": \"Salida registrada exitosamente\", \"hora\": \"" 
                            + salida.getHoraFin() + "\"}");
                    break;
                    
                case "completar-tarea":
                    RegistroDiario tarea = registroService.completarTarea(idEmpleado);
                    out.print("{\"success\": true, \"message\": \"Tarea completada exitosamente\", \"hora\": \"" 
                            + tarea.getAsignacion().getHoraMetaCompletada() + "\"}");
                    break;
                    
                default:
                    out.print("{\"success\": false, \"message\": \"Acción no válida\"}");
            }
            
        } catch (IllegalStateException e) {
            // Errores de validación del negocio
            out.print("{\"success\": false, \"message\": \"" + e.getMessage() + "\"}");
            
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\": false, \"message\": \"Error al procesar la solicitud\"}");
        }
    }

}
