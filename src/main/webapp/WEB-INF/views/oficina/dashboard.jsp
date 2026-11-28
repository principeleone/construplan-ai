<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Usuario" %>
<%@ page import="model.RolUsuario" %>
<%@ page import="java.time.LocalTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%
    // ══════════════════════════════════════════════════════════════════════════
    // VERIFICAR SESIÓN Y ROL
    // ══════════════════════════════════════════════════════════════════════════
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null || (usuario.getRol() != RolUsuario.OFICINA && usuario.getRol() != RolUsuario.ADMIN)) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    
    // ══════════════════════════════════════════════════════════════════════════
    // RECUPERAR ATRIBUTOS DEL SERVLET
    // ══════════════════════════════════════════════════════════════════════════
    String fechaActual = (String) request.getAttribute("fechaActual");
    String semanaActual = (String) request.getAttribute("semanaActual");
    Integer planillasGeneradas = (Integer) request.getAttribute("planillasGeneradas");
    Integer planillasPendientes = (Integer) request.getAttribute("planillasPendientes");
    Integer empleadosActivos = (Integer) request.getAttribute("empleadosActivos");
    Double totalPorPagar = (Double) request.getAttribute("totalPorPagar");
    Integer ajustesPendientes = (Integer) request.getAttribute("ajustesPendientes");
    Integer ticketsPendientes = (Integer) request.getAttribute("ticketsPendientes");
    String mensaje = (String) request.getAttribute("mensaje");
    String error = (String) request.getAttribute("error");
    
    LocalTime horaActual = LocalTime.now();
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard Oficina - ConstruPlan</title>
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
    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <!-- NAVBAR -->
    <!-- ══════════════════════════════════════════════════════════════════════ -->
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
                        <a href="<%= request.getContextPath() %>/oficina/dashboard" 
                           class="px-3 py-2 rounded-md text-sm font-medium bg-primary text-white">
                            Dashboard
                        </a>
                        <a href="<%= request.getContextPath() %>/oficina/planillas" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Planillas
                        </a>
                        <a href="<%= request.getContextPath() %>/oficina/ajustes" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Ajustes
                        </a>
                        <a href="<%= request.getContextPath() %>/oficina/empleados" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Empleados
                        </a>
                        <a href="<%= request.getContextPath() %>/oficina/reportes" 
                           class="px-3 py-2 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-100">
                            Reportes
                        </a>
                    </div>
                </div>
                <div class="flex items-center">
                    <div class="flex items-center mr-4">
                        <div class="w-10 h-10 rounded-full bg-purple-600 text-white flex items-center justify-center font-bold">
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

    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <!-- MENSAJES FLASH -->
    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <% if (mensaje != null) { %>
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-4">
        <div class="bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded relative" role="alert">
            <span class="block sm:inline"><%= mensaje %></span>
        </div>
    </div>
    <% } %>
    
    <% if (error != null) { %>
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-4">
        <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded relative" role="alert">
            <span class="block sm:inline"><%= error %></span>
        </div>
    </div>
    <% } %>

    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <!-- MAIN CONTENT -->
    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <div class="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        
        <!-- Header -->
        <div class="px-4 py-6 sm:px-0">
            <h1 class="text-3xl font-bold text-gray-900">Dashboard Oficina Técnica</h1>
            <p class="mt-2 text-sm text-gray-600"><%= fechaActual %> - <%= horaActual.format(timeFormatter) %></p>
            <p class="text-sm text-gray-600">Semana actual: <span class="font-semibold"><%= semanaActual %></span></p>
        </div>

        <!-- Tarjetas de Estadísticas Principales -->
        <div class="px-4 mb-8">
            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                
                <!-- Planillas Generadas -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Planillas Generadas</p>
                            <p class="text-3xl font-bold text-primary mt-2"><%= planillasGeneradas %></p>
                        </div>
                        <div class="bg-blue-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                            </svg>
                        </div>
                    </div>
                    <p class="text-xs text-gray-500 mt-4">Esta semana</p>
                </div>

                <!-- Planillas Pendientes -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Pendientes de Pago</p>
                            <p class="text-3xl font-bold text-orange-600 mt-2"><%= planillasPendientes %></p>
                        </div>
                        <div class="bg-orange-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                            </svg>
                        </div>
                    </div>
                    <p class="text-xs text-gray-500 mt-4">
                        <a href="<%= request.getContextPath() %>/oficina/planillas?filtro=pendientes" 
                           class="text-orange-600 hover:underline">Ver detalles →</a>
                    </p>
                </div>

                <!-- Empleados Activos -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Empleados Activos</p>
                            <p class="text-3xl font-bold text-green-600 mt-2"><%= empleadosActivos %></p>
                        </div>
                        <div class="bg-green-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"/>
                            </svg>
                        </div>
                    </div>
                    <p class="text-xs text-gray-500 mt-4">Personal en obra</p>
                </div>

                <!-- Total por Pagar -->
                <div class="bg-white rounded-lg shadow p-6 hover:shadow-lg transition">
                    <div class="flex items-center justify-between">
                        <div>
                            <p class="text-sm font-medium text-gray-600">Total por Pagar</p>
                            <p class="text-2xl font-bold text-purple-600 mt-2">S/ <%= String.format("%,.2f", totalPorPagar) %></p>
                        </div>
                        <div class="bg-purple-100 rounded-full p-3">
                            <svg class="h-8 w-8 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                            </svg>
                        </div>
                    </div>
                    <p class="text-xs text-gray-500 mt-4">Esta semana</p>
                </div>

            </div>
        </div>

        <!-- Alertas y Notificaciones -->
        <% if (ajustesPendientes > 0 || ticketsPendientes > 0) { %>
        <div class="px-4 mb-8">
            <div class="bg-yellow-50 border-l-4 border-yellow-400 p-4 rounded">
                <div class="flex">
                    <div class="flex-shrink-0">
                        <svg class="h-5 w-5 text-yellow-400" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                    <div class="ml-3">
                        <h3 class="text-sm font-medium text-yellow-800">Atención requerida</h3>
                        <div class="mt-2 text-sm text-yellow-700">
                            <p>
                                <% if (ajustesPendientes > 0) { %>
                                    • Tienes <strong><%= ajustesPendientes %></strong> ajuste(s) pendiente(s) de aplicar.
                                    <a href="<%= request.getContextPath() %>/oficina/ajustes" class="underline ml-2">Revisar →</a>
                                    <br>
                                <% } %>
                                <% if (ticketsPendientes > 0) { %>
                                    • Hay <strong><%= ticketsPendientes %></strong> ticket(s) pendiente(s) de resolución.
                                    <a href="<%= request.getContextPath() %>/oficina/tickets" class="underline ml-2">Revisar →</a>
                                <% } %>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <% } %>

        <!-- Acciones Rápidas -->
        <div class="px-4 mb-8">
            <h2 class="text-xl font-bold text-gray-900 mb-4">Acciones Rápidas</h2>
            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                
                <a href="<%= request.getContextPath() %>/oficina/planillas?action=generar" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-blue-500">
                    <div class="bg-blue-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Generar Planilla</h3>
                        <p class="text-sm text-gray-600">Crear nueva planilla semanal</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/oficina/planillas" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-green-500">
                    <div class="bg-green-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Ver Planillas</h3>
                        <p class="text-sm text-gray-600">Consultar planillas generadas</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/oficina/ajustes" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-yellow-500">
                    <div class="bg-yellow-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-yellow-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Gestionar Ajustes</h3>
                        <p class="text-sm text-gray-600">Adelantos, bonos, descuentos</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/oficina/empleados" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-purple-500">
                    <div class="bg-purple-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Ver Empleados</h3>
                        <p class="text-sm text-gray-600">Consultar personal activo</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/oficina/reportes" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-red-500">
                    <div class="bg-red-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Generar Reportes</h3>
                        <p class="text-sm text-gray-600">Estadísticas y análisis</p>
                    </div>
                </a>

                <a href="<%= request.getContextPath() %>/oficina/tickets" 
                   class="flex items-center p-4 bg-white rounded-lg shadow hover:shadow-lg transition border-l-4 border-orange-500">
                    <div class="bg-orange-100 rounded-full p-3 mr-4">
                        <svg class="h-8 w-8 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z"/>
                        </svg>
                    </div>
                    <div>
                        <h3 class="font-semibold text-gray-900">Revisar Tickets</h3>
                        <p class="text-sm text-gray-600">Atender inconformidades</p>
                    </div>
                </a>

            </div>
        </div>

        <!-- Resumen de Planillas Recientes -->
        <div class="px-4">
            <h2 class="text-xl font-bold text-gray-900 mb-4">Planillas Recientes</h2>
            <div class="bg-white rounded-lg shadow overflow-hidden">
                <table class="min-w-full divide-y divide-gray-200">
                    <thead class="bg-gray-50">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Empleado</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Periodo</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Horas Base</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Horas Extra</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Total Pago</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Estado</th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Acciones</th>
                        </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200">
                        <tr class="hover:bg-gray-50">
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">#001</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">Juan Pérez García</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">03/02 - 08/02</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">48.0</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">6.0</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">S/ 950.00</td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                    GENERADA
                                </span>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm">
                                <button class="text-blue-600 hover:text-blue-800 mr-3">Ver</button>
                                <button class="text-green-600 hover:text-green-800">Pagar</button>
                            </td>
                        </tr>
                        <tr class="hover:bg-gray-50">
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">#002</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">María López Sánchez</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">03/02 - 08/02</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">48.0</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">4.5</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">S/ 890.50</td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                    PAGADA
                                </span>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm">
                                <button class="text-blue-600 hover:text-blue-800">Ver</button>
                            </td>
                        </tr>
                        <tr class="hover:bg-gray-50">
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">#003</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">Carlos Rodríguez Torres</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">03/02 - 08/02</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">46.5</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">8.0</td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-semibold text-gray-900">S/ 1,025.75</td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                                    GENERADA
                                </span>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm">
                                <button class="text-blue-600 hover:text-blue-800 mr-3">Ver</button>
                                <button class="text-green-600 hover:text-green-800">Pagar</button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
            <div class="mt-4 flex justify-end">
                <a href="<%= request.getContextPath() %>/oficina/planillas" 
                   class="px-4 py-2 bg-primary text-white rounded-md hover:bg-blue-800 transition">
                    Ver todas las planillas →
                </a>
            </div>
        </div>

    </div>

    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <!-- FOOTER -->
    <!-- ══════════════════════════════════════════════════════════════════════ -->
    <footer class="bg-white mt-12 border-t">
        <div class="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
            <p class="text-center text-sm text-gray-500">
                &copy; 2025 ConstruPlan. Sistema de Gestión de Planillas - Oficina Técnica.
            </p>
        </div>
    </footer>

</body>
</html>