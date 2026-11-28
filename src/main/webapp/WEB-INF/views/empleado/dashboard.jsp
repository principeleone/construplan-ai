<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Usuario" %>
<%@ page import="model.RolUsuario" %>
<%@ page import="java.util.List" %>
<%@ page import="model.RegistroDiario" %>
<%@ page import="java.time.LocalTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null || (usuario.getRol() != RolUsuario.EMPLEADO && usuario.getRol() != RolUsuario.ADMIN)) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    
    String fechaActual = (String) request.getAttribute("fechaActual");
    Double horasSemanales = (Double) request.getAttribute("horasSemanales");
    Double horasExtras = (Double) request.getAttribute("horasExtras");
    Integer ticketsAbiertos = (Integer) request.getAttribute("ticketsAbiertos");
    String estadoAsistencia = (String) request.getAttribute("estadoAsistencia");
    
    // Determinar qué botones mostrar según el estado
    boolean puedeRegistrarEntrada = "SIN_ENTRADA".equals(estadoAsistencia);
boolean puedeRegistrarSalida  = "EN_TURNO".equals(estadoAsistencia);
boolean puedeCompletarTarea   = false; // aún no implementado

List<RegistroDiario> ultimosRegistros =
(List<RegistroDiario>) request.getAttribute("ultimosRegistros");
    
    LocalTime horaActual = LocalTime.now();
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard Empleado - ConstruPlan</title>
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
    <nav class="bg-white shadow-lg">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between h-16">
                <div class="flex items-center">
                    <div class="flex-shrink-0 flex items-center">
                        <svg width="40" height="40" viewBox="0 0 50 50" class="mr-3">
                            <rect x="5" y="15" width="15" height="30" fill="#FF6B35" rx="2"/>
                            <rect x="25" y="10" width="15" height="35" fill="#004E89" rx="2"/>
                            <path d="M10 10 L25 5 L40 10" stroke="#FFD23F" stroke-width="3" stroke-linecap="round"/>
                        </svg>
                        <span class="text-2xl font-bold text-primary">ConstruPlan</span>
                    </div>
                    <div class="ml-10 flex items-baseline space-x-4">
                        <a href="<%= request.getContextPath() %>/empleado/dashboard" 
                           class="px-3 py-2 rounded-md text-sm font-medium bg-primary text-white">
                            Dashboard
                        </a>
                        <a href="<%= request.getContextPath() %>/empleado/registro-horas" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Registro de Horas
                        </a>
                        <a href="<%= request.getContextPath() %>/empleado/planillas" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Mis Planillas
                        </a>
                        <a href="<%= request.getContextPath() %>/empleado/tickets" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Tickets
                        </a>
                    </div>
                </div>
                <div class="flex items-center">
                    <div class="flex items-center mr-4">
                        <div class="w-10 h-10 rounded-full bg-primary text-white flex items-center justify-center font-bold">
                            <%= usuario.getUsername().substring(0, 1).toUpperCase() %>
                        </div>
                        <div class="ml-3">
                            <p class="text-sm font-medium text-gray-700"><%= usuario.getUsername() %></p>
                            <p class="text-xs text-gray-500"><%= usuario.getDescripcionRol() %></p>
                        </div>
                    </div>
                    <a href="<%= request.getContextPath() %>/logout" 
                       class="ml-4 px-4 py-2 rounded-md text-sm font-medium bg-red-600 text-white hover:bg-red-700 transition">
                        Cerrar Sesión
                    </a>
                </div>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <div class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- Header -->
        <div class="px-4 py-6 sm:px-0">
            <h1 class="text-3xl font-bold text-gray-900">¡Bienvenido, <%= usuario.getUsername() %>!</h1>
            <p class="mt-2 text-sm text-gray-600">Hoy es <%= fechaActual %> - <%= horaActual.format(timeFormatter) %></p>
        </div>

        <!-- Registro Rápido de Hora -->
        <div class="px-4 mb-8">
            <div class="bg-gradient-to-r from-primary to-blue-800 rounded-lg shadow-xl p-6 text-white">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div>
                        <h2 class="text-2xl font-bold mb-4">Registro de Asistencia</h2>
                        <p class="text-blue-100 mb-6">Registra tu entrada o salida del trabajo</p>
                        <div class="text-5xl font-bold mb-2" id="reloj">
                            <%= horaActual.format(timeFormatter) %>
                        </div>
                        <p class="text-blue-100">Hora actual</p>
                        
                        <!-- Indicador de estado -->
                        <div class="mt-4 px-4 py-2 bg-blue-900 bg-opacity-50 rounded-lg">
                            <p class="text-sm font-semibold">Estado actual:</p>
                            <p class="text-lg">
                                <% if ("SIN_ENTRADA".equals(estadoAsistencia)) { %>
                                    ⏸️ Sin registrar
                               <% } else if ("EN_TURNO".equals(estadoAsistencia)) { %>
    ✅ En turno
<% } else if ("JORNADA_COMPLETA".equals(estadoAsistencia)) { %>
    ✔️ Jornada completa
<% } %>
                            </p>
                        </div>
                    </div>
                    
                    <div class="flex flex-col justify-center space-y-4">
                        <!-- Botón Registrar Entrada -->
                        <button onclick="registrarEntrada()" 
                                <%= !puedeRegistrarEntrada ? "disabled" : "" %>
                                class="btn-registro w-full bg-green-500 hover:bg-green-600 text-white font-bold py-4 px-6 rounded-lg transition duration-200 flex items-center justify-center <%= !puedeRegistrarEntrada ? "opacity-50 cursor-not-allowed" : "" %>">
                            <svg class="h-6 w-6 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 16l-4-4m0 0l4-4m-4 4h14m-5 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h7a3 3 0 013 3v1"/>
                            </svg>
                            Registrar Entrada
                        </button>
                        
                        <!-- Botón Completar Tarea (solo visible en modalidad TAREA) -->
                        <% if (puedeCompletarTarea) { %>
                        <button onclick="completarTarea()" 
                                class="btn-registro w-full bg-yellow-500 hover:bg-yellow-600 text-white font-bold py-4 px-6 rounded-lg transition duration-200 flex items-center justify-center">
                            <svg class="h-6 w-6 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
                            </svg>
                            Tarea Completada
                        </button>
                        <% } %>
                        
                        <!-- Botón Registrar Salida -->
                        <button onclick="registrarSalida()" 
                                <%= !puedeRegistrarSalida ? "disabled" : "" %>
                                class="btn-registro w-full bg-red-500 hover:bg-red-600 text-white font-bold py-4 px-6 rounded-lg transition duration-200 flex items-center justify-center <%= !puedeRegistrarSalida ? "opacity-50 cursor-not-allowed" : "" %>">
                            <svg class="h-6 w-6 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                            </svg>
                            Registrar Salida
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Stats Cards -->
        <div class="px-4 mb-8">
            <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <!-- Horas Semanales -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Horas esta Semana</p>
                            <p class="text-3xl font-bold text-primary mt-2"><%= String.format("%.1f", horasSemanales) %> hrs</p>
                        </div>
                        <div class="bg-blue-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                            </svg>
                        </div>
                    </div>
                    <div class="mt-4">
                        <div class="w-full bg-gray-200 rounded-full h-2">
                            <div class="bg-primary h-2 rounded-full" style="width: <%= Math.min(horasSemanales / 48 * 100, 100) %>%"></div>
                        </div>
                        <p class="text-xs text-gray-500 mt-1">Meta: 48 horas semanales</p>
                    </div>
                </div>

                <!-- Horas Extras -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Horas Extras</p>
                            <p class="text-3xl font-bold text-green-600 mt-2"><%= String.format("%.1f", horasExtras) %> hrs</p>
                        </div>
                        <div class="bg-green-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6"/>
                            </svg>
                        </div>
                    </div>
                    <p class="text-xs text-gray-500 mt-4">Pago adicional por horas extras trabajadas</p>
                </div>

                <!-- Tickets Abiertos -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Tickets Abiertos</p>
                            <p class="text-3xl font-bold text-orange-600 mt-2"><%= ticketsAbiertos %></p>
                        </div>
                        <div class="bg-orange-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z"/>
                            </svg>
                        </div>
                    </div>
                    <p class="text-xs text-gray-500 mt-4">
                        <% if (ticketsAbiertos > 0) { %>
                            <a href="<%= request.getContextPath() %>/empleado/tickets" class="text-orange-600 hover:underline">
                                Ver tickets pendientes →
                            </a>
                        <% } else { %>
                            No tienes tickets pendientes
                        <% } %>
                    </p>
                </div>
            </div>
        </div>

        <!-- Acciones Rápidas -->
        <div class="px-4 mb-8">
            <h2 class="text-xl font-bold text-gray-900 mb-4">Acciones Rápidas</h2>
            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                <a href="<%= request.getContextPath() %>/empleado/registro-horas" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-blue-500">
                    <div class="bg-blue-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Ver Registro</h3>
                        <p class="text-sm text-gray-600">Consulta tus horas trabajadas</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/empleado/planillas" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-green-500">
                    <div class="bg-green-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Mis Planillas</h3>
                        <p class="text-sm text-gray-600">Consulta tus pagos</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/empleado/tickets?action=new" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-orange-500">
                    <div class="bg-orange-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Crear Ticket</h3>
                        <p class="text-sm text-gray-600">Reporta una inconformidad</p>
                    </div>
                </a>
            </div>
        </div>

        <!-- Últimos Registros (Ejemplo) -->
        <div class="px-4">
            <h2 class="text-xl font-bold text-gray-900 mb-4">Últimos Registros</h2>
            <div class="bg-white rounded-lg shadow overflow-hidden">
                <table class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Fecha</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Entrada</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Salida</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Horas</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Estado</th>
                        </tr>
                    </thead>
                   <tbody class="bg-white divide-y divide-gray-200">
<% if (ultimosRegistros != null && !ultimosRegistros.isEmpty()) { 
       for (RegistroDiario r : ultimosRegistros) { %>

    <tr class="hover:bg-gray-50">
        <td class="px-6 py-4 text-sm text-gray-900">
            <%= r.getAsignacion().getFecha() %>
        </td>
        <td class="px-6 py-4 text-sm text-gray-900">
            <%= r.getHoraInicio() != null ? r.getHoraInicio() : "-" %>
        </td>
        <td class="px-6 py-4 text-sm text-gray-900">
            <%= r.getHoraFin() != null ? r.getHoraFin() : "-" %>
        </td>
        <td class="px-6 py-4 text-sm font-medium text-gray-900">
            <%= r.getHorasTrabajadas() %> hrs
        </td>
        <td class="px-6 py-4 whitespace-nowrap">
            <span class="px-2 py-1 text-xs font-semibold rounded-full
                <%= "APROBADO".equals(r.getEstado()) ? 
                    "bg-green-100 text-green-800" :
                    "bg-yellow-100 text-yellow-800" %>">
                <%= r.getEstado() %>
            </span>
        </td>
    </tr>

<%     }
   } else { %>

    <tr>
        <td colspan="5" class="px-6 py-4 text-center text-gray-500">
            No hay registros aún.
        </td>
    </tr>

<% } %>
</tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Footer -->
    <footer class="bg-white mt-12">
        <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
            <p class="text-center text-sm text-gray-500">
                &copy; 2024 ConstruPlan. Todos los derechos reservados.
            </p>
        </div>
    </footer>

    <script>
        // ══════════════════════════════════════════════════════════════════════════
        // RELOJ EN TIEMPO REAL
        // ══════════════════════════════════════════════════════════════════════════
        function actualizarReloj() {
            const ahora = new Date();
            const horas = String(ahora.getHours()).padStart(2, '0');
            const minutos = String(ahora.getMinutes()).padStart(2, '0');
            document.getElementById('reloj').textContent = horas + ':' + minutos;
        }
        
        setInterval(actualizarReloj, 1000);
        
        // ══════════════════════════════════════════════════════════════════════════
        // FUNCIONES DE REGISTRO DE ASISTENCIA
        // ══════════════════════════════════════════════════════════════════════════
        
        function registrarEntrada() {
            if (!confirm('¿Confirmar registro de entrada?')) {
                return;
            }
            
            enviarRegistro('entrada', 'Entrada registrada', 'green');
        }
        
        function registrarSalida() {
            if (!confirm('¿Confirmar registro de salida?')) {
                return;
            }
            
            enviarRegistro('salida', 'Salida registrada', 'red');
        }
        
        function completarTarea() {
            if (!confirm('¿Confirmar que completaste la tarea?')) {
                return;
            }
            
            enviarRegistro('completar-tarea', 'Tarea completada', 'yellow');
        }
        
        // ══════════════════════════════════════════════════════════════════════════
        // FUNCIÓN GENÉRICA PARA ENVIAR REGISTROS VÍA AJAX
        // ══════════════════════════════════════════════════════════════════════════
        function enviarRegistro(accion, mensajeExito, color) {
            // Deshabilitar botones mientras se procesa
            deshabilitarBotones(true);
            
            fetch('<%= request.getContextPath() %>/empleado/registro-asistencia', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: 'accion=' + accion
            })
            .then(response => response.json())
            .then(data => {
            	console.log(data);
                if (data.success) {
                    mostrarNotificacion(mensajeExito + ' a las ' + data.hora, 'success', color);
                    // Recargar página después de 1.5 segundos para actualizar el dashboard
                    setTimeout(() => {
                        window.location.reload();
                    }, 1500);
                } else {
                    mostrarNotificacion(data.message, 'error', 'red');
                    deshabilitarBotones(false);
                }
            })
            .catch(error => {
                console.error('Error:', error);
                mostrarNotificacion('Error al conectar con el servidor', 'error', 'red');
                deshabilitarBotones(false);
            });
        }
        
        // ══════════════════════════════════════════════════════════════════════════
        // NOTIFICACIONES VISUALES
        // ══════════════════════════════════════════════════════════════════════════
        function mostrarNotificacion(mensaje, tipo, color) {
            // Crear elemento de notificación
            const notificacion = document.createElement('div');
            notificacion.className = 'fixed top-4 right-4 px-6 py-4 rounded-lg shadow-lg text-white z-50 transform transition-all duration-500 translate-x-96';
            notificacion.style.backgroundColor = color === 'green' ? '#10b981' : color === 'red' ? '#ef4444' : '#f59e0b';
            notificacion.innerHTML = `
                <div class="flex items-center">
                    <svg class="h-6 w-6 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        ${tipo eq 'success'  
                            ? '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>'
                            : '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>'}
                    </svg>
                    <span class="font-semibold">${mensaje}</span>
                </div>
            `;
            
            document.body.appendChild(notificacion);
            
            // Animar entrada
            setTimeout(() => {
                notificacion.style.transform = 'translateX(0)';
            }, 100);
            
            // Remover después de 3 segundos
            setTimeout(() => {
                notificacion.style.transform = 'translateX(400px)';
                setTimeout(() => {
                    document.body.removeChild(notificacion);
                }, 500);
            }, 3000);
        }
        
        // ══════════════════════════════════════════════════════════════════════════
        // DESHABILITAR/HABILITAR BOTONES
        // ══════════════════════════════════════════════════════════════════════════
        function deshabilitarBotones(deshabilitar) {
            const botones = document.querySelectorAll('.btn-registro');
            botones.forEach(btn => {
                btn.disabled = deshabilitar;
                if (deshabilitar) {
                    btn.classList.add('opacity-50', 'cursor-not-allowed');
                } else {
                    btn.classList.remove('opacity-50', 'cursor-not-allowed');
                }
            });
        }
    </script>
</body>
</html>