<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%@ attribute name="active" required="false" %>

<c:if test="${not empty sessionScope.usuario}">
<nav class="bg-white shadow-lg">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">

            <!-- Logo y menú -->
            <div class="flex items-center">
                <div class="flex-shrink-0 flex items-center">
                    <svg width="40" height="40" viewBox="0 0 50 50" class="mr-3">
                        <rect x="5" y="15" width="15" height="30" fill="#FF6B35" rx="2"/>
                        <rect x="25" y="10" width="15" height="35" fill="#004E89" rx="2"/>
                        <path d="M10 10 L25 5 L40 10"
                              stroke="#FFD23F" stroke-width="3"
                              stroke-linecap="round"/>
                    </svg>
                    <span class="text-2xl font-bold text-primary">ConstruPlan</span>
                </div>

                <!-- MENÚ DINÁMICO -->
                <div class="ml-10 flex items-baseline space-x-4">

    <c:choose>
                    <%-- ================= EMPLEADO ================= --%>
        <c:when test="${sessionScope.usuario.rol == 'EMPLEADO'}">

            <a href="${pageContext.request.contextPath}/empleado/dashboard"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'inicio' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Inicio
            </a>

            <a href="${pageContext.request.contextPath}/empleado/jornada"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'jornada' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Mi Jornada
            </a>

            <a href="${pageContext.request.contextPath}/empleado/horas"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'horas' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Mis Horas
            </a>

            <a href="${pageContext.request.contextPath}/empleado/pago"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'pago' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Mi Pago
            </a>

            <a href="${pageContext.request.contextPath}/tickets"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'tickets' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Tickets
            </a>

        </c:when>

        <%-- ================= CAMPO ================= --%>
        <c:when test="${sessionScope.usuario.rol == 'CAMPO'}">

            <a href="${pageContext.request.contextPath}/campo/dashboard"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'dashboard' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Inicio
            </a>

            <a href="${pageContext.request.contextPath}/campo/proyectos"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'proyectos' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Proyectos
            </a>

            <a href="${pageContext.request.contextPath}/campo/tareas"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'tareas' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Tareas
            </a>
            
            <a href="${pageContext.request.contextPath}/campo/metas"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'metas' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Metas
            </a>

            <a href="${pageContext.request.contextPath}/campo/asignaciones"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'asignaciones' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Asignaciones
            </a>

            <a href="${pageContext.request.contextPath}/campo/produccion"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'produccion' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Producción
            </a>

            <a href="${pageContext.request.contextPath}/tickets"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'tickets' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Tickets
            </a>

        </c:when>

        <%-- ================= OFICINA ================= --%>
        <c:when test="${sessionScope.usuario.rol == 'OFICINA'}">

            <a href="${pageContext.request.contextPath}/oficina/dashboard"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'inicio' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Inicio
            </a>

            <a href="${pageContext.request.contextPath}/oficina/empleados"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'empleados' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Empleados
            </a>

            <a href="${pageContext.request.contextPath}/oficina/sueldos"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'sueldos' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Sueldos
            </a>

            <a href="${pageContext.request.contextPath}/planillas"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'planillas' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Planillas
            </a>

            <a href="${pageContext.request.contextPath}/ajustes"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'ajustes' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Ajustes
            </a>

            <a href="${pageContext.request.contextPath}/reportes"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'reportes' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Reportes
            </a>

        </c:when>

        <%-- ================= ADMIN ================= --%>
        <c:when test="${sessionScope.usuario.rol == 'ADMIN'}">

            <a href="${pageContext.request.contextPath}/admin/dashboard"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'dashboard' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Dashboard
            </a>

            <a href="${pageContext.request.contextPath}/admin/usuarios"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'usuarios' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Usuarios
            </a>

            <a href="${pageContext.request.contextPath}/admin/empleados"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'empleados' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Empleados
            </a>

            <a href="${pageContext.request.contextPath}/admin/configuracion"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'configuracion' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Configuración
            </a>

            <a href="${pageContext.request.contextPath}/admin/reportes"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'reportes' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Reportes
            </a>

            <a href="${pageContext.request.contextPath}/admin/auditoria"
               class="px-3 py-2 rounded-md text-sm font-medium
               ${active == 'auditoria' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                Auditoría
            </a>

        </c:when>

                     
                        <c:when test="${sessionScope.usuario.rol == 'CAMPO'}">
                            <a href="${pageContext.request.contextPath}/campo/dashboard"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'dashboard' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Dashboard
                            </a>

                            <a href="${pageContext.request.contextPath}/campo/asignaciones"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'asignaciones' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Asignaciones
                            </a>

                            <a href="${pageContext.request.contextPath}/campo/validaciones"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'validaciones' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Validaciones
                            </a>
                        </c:when>

                    
                        <c:when test="${sessionScope.usuario.rol == 'OFICINA'}">
                            <a href="${pageContext.request.contextPath}/oficina/dashboard"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'dashboard' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Dashboard
                            </a>

                            <a href="${pageContext.request.contextPath}/planillas"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'planillas' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Planillas
                            </a>

                            <a href="${pageContext.request.contextPath}/ajustes"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'ajustes' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Ajustes
                            </a>
                        </c:when>

                     
                        <c:when test="${sessionScope.usuario.rol == 'ADMIN'}">
                            <a href="${pageContext.request.contextPath}/admin/dashboard"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'dashboard' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Dashboard
                            </a>

                            <a href="${pageContext.request.contextPath}/admin/usuarios"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'usuarios' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Usuarios
                            </a>

                            <a href="${pageContext.request.contextPath}/admin/empleados"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'empleados' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Empleados
                            </a>

                            <a href="${pageContext.request.contextPath}/admin/reportes"
                               class="px-3 py-2 rounded-md text-sm font-medium
                               ${active == 'reportes' ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'}">
                                Reportes
                            </a>
                        </c:when>

                    </c:choose>

                </div>
            </div>

            <!-- Usuario -->
            <div class="flex items-center">
                <div class="flex items-center mr-4">
                    <div class="w-10 h-10 rounded-full bg-primary text-white
                                flex items-center justify-center font-bold">
                        ${fn:toUpperCase(fn:substring(sessionScope.usuario.username,0,1))}
                    </div>

                    <div class="ml-3">
                        <p class="text-sm font-medium text-gray-700">
                            ${sessionScope.usuario.username}
                        </p>
                        <p class="text-xs text-gray-500">
                            ${sessionScope.usuario.descripcionRol}
                        </p>
                    </div>
                </div>

                <a href="${pageContext.request.contextPath}/logout"
                   class="ml-4 px-4 py-2 rounded-md text-sm font-medium
                          bg-red-600 text-white hover:bg-red-700 transition">
                    Cerrar Sesión
                </a>
            </div>

        </div>
    </div>
</nav>
</c:if>
