package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.RolUsuario;
import model.Usuario;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@WebServlet("/oficina/dashboard")
public class OficinaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    public OficinaServlet() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // ══════════════════════════════════════════════════════════════════════
        // VERIFICAR SESIÓN Y ROL
        // ══════════════════════════════════════════════════════════════════════
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        // Verificar que sea OFICINA o ADMIN
        if (usuario.getRol() != RolUsuario.OFICINA && usuario.getRol() != RolUsuario.ADMIN) {
            response.sendRedirect(request.getContextPath() + usuario.getDashboardUrl());
            return;
        }
        
        // ══════════════════════════════════════════════════════════════════════
        // PREPARAR DATOS ESTÁTICOS PARA EL DASHBOARD
        // ══════════════════════════════════════════════════════════════════════
        
        // Fecha actual formateada
        LocalDate hoy = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEEE, dd 'de' MMMM 'de' yyyy", new Locale("es", "PE"));
        String fechaActual = hoy.format(formatter);
        
        // Datos estadísticos (estáticos por ahora)
        int planillasGeneradas = 8;      // Planillas generadas esta semana
        int planillasPendientes = 3;     // Planillas pendientes de pago
        int empleadosActivos = 45;       // Total de empleados activos
        double totalPorPagar = 38500.50; // Total a pagar esta semana
        
        // Datos de la semana actual
        LocalDate inicioSemana = hoy.with(java.time.DayOfWeek.MONDAY);
        LocalDate finSemana = inicioSemana.plusDays(5); // Lunes a Sábado
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String semanaActual = inicioSemana.format(dateFormatter) + " - " + finSemana.format(dateFormatter);
        
        // Alertas y notificaciones
        int ajustesPendientes = 2;
        int ticketsPendientes = 5;
        
        // ══════════════════════════════════════════════════════════════════════
        // RECUPERAR MENSAJES DE SESIÓN (si existen)
        // ══════════════════════════════════════════════════════════════════════
        String mensaje = (String) session.getAttribute("mensaje");
        String error = (String) session.getAttribute("error");
        session.removeAttribute("mensaje");
        session.removeAttribute("error");
        
        // ══════════════════════════════════════════════════════════════════════
        // PASAR ATRIBUTOS A LA VISTA
        // ══════════════════════════════════════════════════════════════════════
        request.setAttribute("fechaActual", fechaActual);
        request.setAttribute("semanaActual", semanaActual);
        request.setAttribute("planillasGeneradas", planillasGeneradas);
        request.setAttribute("planillasPendientes", planillasPendientes);
        request.setAttribute("empleadosActivos", empleadosActivos);
        request.setAttribute("totalPorPagar", totalPorPagar);
        request.setAttribute("ajustesPendientes", ajustesPendientes);
        request.setAttribute("ticketsPendientes", ticketsPendientes);
        request.setAttribute("mensaje", mensaje);
        request.setAttribute("error", error);
        
        // Forward a la vista
        request.getRequestDispatcher("/WEB-INF/views/oficina/dashboard.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
}