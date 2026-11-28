<%-- tareas.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Tarea" %>
<%@ page import="java.util.List" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/ui" %>
<%
    List<Tarea> tareas = (List<Tarea>) request.getAttribute("tareas");
    String mensaje = (String) session.getAttribute("mensaje");
    String error = (String) session.getAttribute("error");
    
    // Limpiar mensajes de sesión
    session.removeAttribute("mensaje");
    session.removeAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestión de Tareas - ConstruPlan</title>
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
    <ui:header active="tareas" />
    
    <!-- Main Content -->
    <div class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- Header con botón agregar -->
        <div class="px-4 py-6 sm:px-0 flex justify-between items-center">
            <div>
                <h1 class="text-3xl font-bold text-gray-900">Gestión de Tareas</h1>
                <p class="mt-2 text-sm text-gray-600">Administra las tareas disponibles para asignación</p>
            </div>
            <a href="<%= request.getContextPath() %>/campo/tareas?action=new" 
               class="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary hover:bg-blue-800 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary transition">
                <svg class="h-5 w-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                </svg>
                Nueva Tarea
            </a>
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
                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">Buscar</label>
                        <input type="text" id="searchInput" placeholder="Buscar por nombre..." 
                               class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-primary focus:border-primary">
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">Filtrar por Unidad</label>
                        <select id="filterUnidad" class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-primary focus:border-primary">
                            <option value="">Todas las unidades</option>
                            <option value="m2">Metro cuadrado (m²)</option>
                            <option value="ml">Metro lineal (ml)</option>
                            <option value="unidad">Unidad</option>
                            <option value="hora">Hora</option>
                            <option value="kg">Kilogramo (kg)</option>
                        </select>
                    </div>
                    <div class="flex items-end">
                        <button type="button" onclick="resetFilters()" 
                                class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50 transition">
                            Limpiar filtros
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Tabla de tareas -->
        <div class="px-4">
            <div class="bg-white shadow rounded-lg overflow-hidden">
                <table class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Nombre</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Descripción</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Unidad de Medida</th>
                            <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Acciones</th>
                        </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200" id="tareasTable">
                        <% 
                        if (tareas != null && !tareas.isEmpty()) {
                            for (Tarea t : tareas) { 
                                // Colores para las unidades de medida
                                String unidadColor = "";
                                String unidadText = "";
                                switch(t.getUnidadMedida()) {
                                    case "m2": 
                                        unidadColor = "bg-blue-100 text-blue-800";
                                        unidadText = "m²";
                                        break;
                                    case "ml": 
                                        unidadColor = "bg-green-100 text-green-800";
                                        unidadText = "ml";
                                        break;
                                    case "unidad": 
                                        unidadColor = "bg-purple-100 text-purple-800";
                                        unidadText = "Unidad";
                                        break;
                                    case "hora": 
                                        unidadColor = "bg-yellow-100 text-yellow-800";
                                        unidadText = "Hora";
                                        break;
                                    case "kg": 
                                        unidadColor = "bg-red-100 text-red-800";
                                        unidadText = "kg";
                                        break;
                                    default: 
                                        unidadColor = "bg-gray-100 text-gray-800";
                                        unidadText = t.getUnidadMedida();
                                }
                        %>
                        <tr class="hover:bg-gray-50 tarea-row" 
                            data-nombre="<%= t.getNombre().toLowerCase() %>"
                            data-unidad="<%= t.getUnidadMedida() %>">
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                #<%= t.getIdTarea() %>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <div class="flex items-center">
                                    <div class="h-10 w-10 flex-shrink-0">
                                        <div class="h-10 w-10 rounded-full bg-accent text-gray-800 flex items-center justify-center font-bold">
                                            <%= t.getNombre().substring(0, 1).toUpperCase() %>
                                        </div>
                                    </div>
                                    <div class="ml-4">
                                        <div class="text-sm font-medium text-gray-900"><%= t.getNombre() %></div>
                                    </div>
                                </div>
                            </td>
                            <td class="px-6 py-4">
                                <div class="text-sm text-gray-900 max-w-xs truncate" title="<%= t.getDescripcion() %>">
                                    <%= t.getDescripcion() != null && !t.getDescripcion().isEmpty() ? t.getDescripcion() : "Sin descripción" %>
                                </div>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full <%= unidadColor %>">
                                    <%= unidadText %>
                                </span>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                <a href="<%= request.getContextPath() %>/campo/tareas?action=edit&id=<%= t.getIdTarea() %>" 
                                   class="text-primary hover:text-blue-900 mr-4" title="Editar">
                                    <svg class="inline h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                                    </svg>
                                </a>
                                <a href="<%= request.getContextPath() %>/meta?action=list&tareaId=<%= t.getIdTarea() %>" 
                                   class="text-secondary hover:text-orange-900 mr-4" title="Ver Metas">
                                    <svg class="inline h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
                                    </svg>
                                </a>
                                <a href="#" onclick="confirmarEliminar(<%= t.getIdTarea() %>)" 
                                   class="text-red-600 hover:text-red-900" title="Eliminar">
                                    <svg class="inline h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                                    </svg>
                                </a>
                            </td>
                        </tr>
                        <% 
                            }
                        } else {
                        %>
                        <tr>
                            <td colspan="5" class="px-6 py-12 text-center">
                                <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
                                </svg>
                                <h3 class="mt-2 text-sm font-medium text-gray-900">No hay tareas</h3>
                                <p class="mt-1 text-sm text-gray-500">Comienza creando una nueva tarea.</p>
                                <div class="mt-6">
                                    <a href="<%= request.getContextPath() %>/campo/tareas?action=new" 
                                       class="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary hover:bg-blue-700">
                                        <svg class="h-5 w-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                                        </svg>
                                        Nueva Tarea
                                    </a>
                                </div>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <script>
        // Función de búsqueda y filtrado
        document.getElementById('searchInput').addEventListener('keyup', filterTable);
        document.getElementById('filterUnidad').addEventListener('change', filterTable);

        function filterTable() {
            const searchValue = document.getElementById('searchInput').value.toLowerCase();
            const unidadValue = document.getElementById('filterUnidad').value;
            const rows = document.querySelectorAll('.tarea-row');

            rows.forEach(row => {
                const nombre = row.getAttribute('data-nombre');
                const unidad = row.getAttribute('data-unidad');

                const matchSearch = nombre.includes(searchValue);
                const matchUnidad = unidadValue === '' || unidad === unidadValue;

                if (matchSearch && matchUnidad) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        }

        function resetFilters() {
            document.getElementById('searchInput').value = '';
            document.getElementById('filterUnidad').value = '';
            filterTable();
        }

        function confirmarEliminar(id) {
            if (confirm('¿Está seguro de eliminar esta tarea?\n\nNota: Solo se podrá eliminar si no tiene asignaciones relacionadas.')) {
                window.location.href = '<%= request.getContextPath() %>/campo/tareas?action=delete&id=' + id;
            }
        }
    </script>
</body>
</html>