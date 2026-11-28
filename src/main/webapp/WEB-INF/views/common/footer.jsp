<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Usuario" %>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    String rol = usuario != null ? usuario.getRol().getDescripcion() : "";
    int year = java.time.Year.now().getValue();

    String mensajeRol = "";
    switch (rol) {
        case "EMPLEADO":
            mensajeRol = "Registro y consulta de jornada laboral";
            break;
        case "CAMPO":
            mensajeRol = "Gestión de tareas y validación de producción";
            break;
        case "OFICINA":
            mensajeRol = "Gestión de planillas y pagos";
            break;
        case "ADMIN":
            mensajeRol = "Administración del sistema";
            break;
        default:
            mensajeRol = "Sistema ConstruPlan";
    }
%>

<footer class="bg-white mt-12 border-t">
    <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8
                flex flex-col sm:flex-row justify-between items-center gap-2">

        <p class="text-sm text-gray-500">
            © <%= year %> ConstruPlan. Todos los derechos reservados.
        </p>

        <p class="text-xs text-gray-400">
            <%= mensajeRol %>
        </p>

        <p class="text-xs text-gray-400">
            Usuario: <strong><%= usuario != null ? usuario.getUsername() : "" %></strong>
            | Rol: <strong><%= rol %></strong>
        </p>
    </div>
</footer>