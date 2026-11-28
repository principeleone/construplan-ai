<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.AsignacionTarea" %>
<%@ page import="model.Usuario" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/ui" %>
<%
    List<AsignacionTarea> asignaciones = (List<AsignacionTarea>) request.getAttribute("asignaciones");
    String mensaje = (String) session.getAttribute("mensaje");
    String error = (String) session.getAttribute("error");
    String fechaFiltro = (String) request.getAttribute("fechaFiltro");
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd");
    
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    boolean esCampo = usuario != null && "CAMPO".equals(usuario.getRol().name());
    
    // Limpiar mensajes de sesión
    session.removeAttribute("mensaje");
    session.removeAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Asignaciones de Tareas - ConstruPlan</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    colors: {
                        primary: '#004E89',
                        secondary: '#FF6B35',
                        accent: '#FFD23F',
                    }
                }
            }
        }
    </script>
</head>
<body class="bg-gray-50">
    <!-- Navbar -->
    <ui:header active="asignaciones" />
    
    <!-- Main Content -->
    <div class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- Header con botón agregar -->
        <div class="px-4 py-6 sm:px-0 flex justify-between items-center">
            <div>
                <h1 class="text-3xl font-bold text-gray-900">Asignaciones de Tareas</h1>
                <p class="mt-2 text-sm text-gray-600">Asigna tareas a los empleados por proyecto y fecha</p>
            </div>
            <div class="flex space-x-4">
                <a href="<%= request.getContextPath() %>/campo/asignaciones?action=new" 
                   class="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary hover:bg-blue-800 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary transition">
                    <svg class="h-5 w-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                    </svg>
                    Nueva Asignación
                </a>
            </div>
        </div>

        <!-- Mensajes de alerta -->
        <% if (mensaje != null) { %>
        <div class="px-4 mb-4">
            <div class="bg-green-50 border-l-4 border-green-400 p-4 rounded">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <svg class="h-5 w-5 text-green-400" viewBox="0 0 20 20" fill="currentColor">
                            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                    <div class="ml-3">
                        <p class="text-sm text-green-700"><%= mensaje %></p>
                    </div>
                </div>
            </div>
        </div>
        <% } %>

        <% if (error != null) { %>
        <div class="px-4 mb-4">
            <div class="bg-red-50 border-l-4 border-red-400 p-4 rounded">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <svg class="h-5 w-5 text-red-400" viewBox="0 0 20 20" fill="currentColor">
                            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                    <div class="ml-3">
                        <p class="text-sm text-red-700"><%= error %></p>
                    </div>
                </div>
            </div>
        </div>
        <% } %>

        <!-- Filtros y búsqueda -->
        <div class="px-4 mb-6">
            <div class="bg-white p-4 rounded-lg shadow">
                <form method="get" action="<%= request.getContextPath() %>/campo/asignaciones" class="grid grid-cols-1 md:grid-cols-4 gap-4">
                    <input type="hidden" name="action" value="list">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">Filtrar por Fecha</label>
                        <input type="date" name="fecha" value="<%= fechaFiltro != null ? fechaFiltro : "" %>"
                               class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-primary focus:border-primary">
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">Acción</label>
                        <div class="flex space-x-2">
                            <button type="submit" 
                                    class="flex-1 px-4 py-2 bg-primary text-white rounded-md hover:bg-blue-800 transition">
                                Filtrar
                            </button>
                            <% if (fechaFiltro != null && !fechaFiltro.isEmpty()) { %>
                            <a href="<%= request.getContextPath() %>/campo/asignaciones" 
                               class="flex-1 px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50 transition text-center">
                                Limpiar
                            </a>
                            <% } %>
                        </div>
                    </div>
                    <div class="md:col-span-2 flex items-end">
                        <p class="text-sm text-gray-500">
                            <%= fechaFiltro != null ? "Mostrando asignaciones del " + sdf.format(sdfInput.parse(fechaFiltro)) : 
                               "Mostrando todas las asignaciones" %>
                        </p>
                    </div>
                </form>
            </div>
        </div>

        <!-- Tabla de asignaciones -->
        <div class="px-4">
            <div class="bg-white shadow rounded-lg overflow-hidden">
                <% if (asignaciones != null && !asignaciones.isEmpty()) { %>
                <div class="overflow-x-auto">
                    <table class="min-w-full divide-y divide-gray-200">
                        <thead class="bg-gray-50">
                            <tr>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Fecha</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Empleado</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Proyecto</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Tarea</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Meta</th>
                                <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Asignado por</th>
                                <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Acciones</th>
                            </tr>
                        </thead>
                        <tbody class="bg-white divide-y divide-gray-200">
                            <% for (AsignacionTarea a : asignaciones) { 
                                boolean puedeEditar = !esCampo || a.getAsignador().getIdUsuario() == usuario.getIdUsuario();
                            %>
                            <tr class="hover:bg-gray-50">
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="text-sm text-gray-900"><%= sdf.format(a.getFecha()) %></div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="flex items-center">
                                        <div class="h-10 w-10 flex-shrink-0">
                                            <div class="h-10 w-10 rounded-full bg-accent text-gray-800 flex items-center justify-center font-bold">
                                                <%= a.getEmpleado().getNombres().charAt(0) %><%= a.getEmpleado().getApellidos().charAt(0) %>
                                            </div>
                                        </div>
                                        <div class="ml-4">
                                            <div class="text-sm font-medium text-gray-900">
                                                <%= a.getEmpleado().getNombres() %> <%= a.getEmpleado().getApellidos() %>
                                            </div>
                                            <div class="text-sm text-gray-500"><%= a.getEmpleado().getDni() %></div>
                                        </div>
                                    </div>
                                </td>
                                <td class="px-6 py-4">
                                    <div class="text-sm text-gray-900"><%= a.getProyecto().getNombre() %></div>
                                    <div class="text-xs text-gray-500 truncate max-w-xs"><%= a.getProyecto().getDescripcion() %></div>
                                </td>
                                <td class="px-6 py-4">
                                    <div class="text-sm text-gray-900"><%= a.getTarea().getNombre() %></div>
                                    <div class="text-xs text-gray-500"><%= a.getTarea().getUnidadMedida() %></div>
                                </td>
                                <td class="px-6 py-4">
                                    <div class="text-sm font-medium text-gray-900">
                                        <%= String.format("%.2f", a.getMeta().getCantidad()) %> <%= a.getTarea().getUnidadMedida() %>
                                    </div>
                                    <div class="text-xs text-gray-500">
                                        ≈ <%= String.format("%.2f", a.getMeta().getHorasEquivalentes()) %> horas
                                    </div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="text-sm text-gray-900"><%= a.getAsignador().getUsername() %></div>
                                    <div class="text-xs text-gray-500"><%= a.getAsignador().getRol().getDescripcion() %></div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                    <a href="<%= request.getContextPath() %>/campo/asignaciones?action=view&id=<%= a.getIdAsignacion() %>" 
                                       class="text-primary hover:text-blue-900 mr-3" title="Ver Detalle">
                                        <svg class="inline h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/>
                                        </svg>
                                    </a>
                                    <% if (puedeEditar) { %>
                                    <a href="<%= request.getContextPath() %>/campo/asignaciones?action=edit&id=<%= a.getIdAsignacion() %>" 
                                       class="text-secondary hover:text-orange-900 mr-3" title="Editar">
                                        <svg class="inline h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                                        </svg>
                                    </a>
                                    <a href="#" onclick="confirmarEliminar(<%= a.getIdAsignacion() %>)" 
                                       class="text-red-600 hover:text-red-900" title="Eliminar">
                                        <svg class="inline h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                                        </svg>
                                    </a>
                                    <% } %>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
                <% } else { %>
                <div class="px-6 py-12 text-center">
                    <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
                    </svg>
                    <h3 class="mt-2 text-sm font-medium text-gray-900">No hay asignaciones</h3>
                    <p class="mt-1 text-sm text-gray-500">
                        <%= fechaFiltro != null ? "No hay asignaciones para la fecha seleccionada" : 
                           "Comienza creando una nueva asignación" %>
                    </p>
                    <div class="mt-6">
                        <a href="<%= request.getContextPath() %>/campo/asignaciones?action=new" 
                           class="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary hover:bg-blue-700">
                            <svg class="h-5 w-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                            </svg>
                            Nueva Asignación
                        </a>
                    </div>
                </div>
                <% } %>
            </div>
        </div>
    </div>

    <script>
        function confirmarEliminar(id) {
            if (confirm('¿Está seguro de eliminar esta asignación?\n\nEsta acción no se puede deshacer.')) {
                window.location.href = '<%= request.getContextPath() %>/campo/asignaciones?action=delete&id=' + id;
            }
        }
        
        // Establecer fecha por defecto en el filtro si está vacío
        document.addEventListener('DOMContentLoaded', function() {
            const fechaInput = document.querySelector('input[name="fecha"]');
            if (fechaInput && !fechaInput.value) {
                const today = new Date().toISOString().split('T')[0];
                fechaInput.value = today;
            }
        });
    </script>
</body>
</html>