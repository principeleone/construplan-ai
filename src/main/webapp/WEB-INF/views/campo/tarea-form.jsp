<%-- tarea-form.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Tarea" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/ui" %>
<%
    Tarea tarea = (Tarea) request.getAttribute("tarea");
    String action = (String) request.getAttribute("action");
    boolean isEdit = "update".equals(action);
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= isEdit ? "Editar" : "Nueva" %> Tarea - ConstruPlan</title>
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
    <div class="max-w-4xl mx-auto py-6 sm:px-6 lg:px-8">
        <!-- Breadcrumb -->
        <div class="px-4 mb-6">
            <nav class="flex" aria-label="Breadcrumb">
                <ol class="flex items-center space-x-2">
                    <li>
                        <a href="<%= request.getContextPath() %>/campo/dashboard" class="text-gray-500 hover:text-gray-700">
                            <svg class="h-5 w-5" fill="currentColor" viewBox="0 0 20 20">
                                <path d="M10.707 2.293a1 1 0 00-1.414 0l-7 7a1 1 0 001.414 1.414L4 10.414V17a1 1 0 001 1h2a1 1 0 001-1v-2a1 1 0 011-1h2a1 1 0 011 1v2a1 1 0 001 1h2a1 1 0 001-1v-6.586l.293.293a1 1 0 001.414-1.414l-7-7z"/>
                            </svg>
                        </a>
                    </li>
                    <li class="flex items-center">
                        <svg class="h-5 w-5 text-gray-400" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M7.293 14.707a1 1 0 010-1.414L10.586 10 7.293 6.707a1 1 0 011.414-1.414l4 4a1 1 0 010 1.414l-4 4a1 1 0 01-1.414 0z" clip-rule="evenodd"/>
                        </svg>
                        <a href="<%= request.getContextPath() %>/campo/tareas" class="ml-2 text-gray-500 hover:text-gray-700">
                            Tareas
                        </a>
                    </li>
                    <li class="flex items-center">
                        <svg class="h-5 w-5 text-gray-400" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M7.293 14.707a1 1 0 010-1.414L10.586 10 7.293 6.707a1 1 0 011.414-1.414l4 4a1 1 0 010 1.414l-4 4a1 1 0 01-1.414 0z" clip-rule="evenodd"/>
                        </svg>
                        <span class="ml-2 text-gray-700 font-medium"><%= isEdit ? "Editar" : "Nueva" %></span>
                    </li>
                </ol>
            </nav>
        </div>

        <!-- Header -->
        <div class="px-4 mb-6">
            <h1 class="text-3xl font-bold text-gray-900">
                <%= isEdit ? "Editar Tarea" : "Nueva Tarea" %>
            </h1>
            <p class="mt-2 text-sm text-gray-600">
                <%= isEdit ? "Modifica los datos de la tarea" : "Complete el formulario para crear una nueva tarea" %>
            </p>
        </div>

        <!-- Mensaje de error -->
        <% if (error != null) { %>
        <div class="px-4 mb-6">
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

        <!-- Formulario -->
        <div class="px-4">
            <form action="<%= request.getContextPath() %>/campo/tareas" method="post" id="tareaForm" 
                  class="bg-white shadow rounded-lg p-6">
                
                <input type="hidden" name="action" value="<%= action %>">
                <% if (isEdit && tarea != null) { %>
                    <input type="hidden" name="id" value="<%= tarea.getIdTarea() %>">
                <% } %>

                <div class="space-y-6">
                    <!-- Nombre -->
                    <div>
                        <label for="nombre" class="block text-sm font-medium text-gray-700 mb-2">
                            Nombre de la Tarea <span class="text-red-500">*</span>
                        </label>
                        <input type="text" 
                               id="nombre" 
                               name="nombre" 
                               value="<%= tarea != null ? tarea.getNombre() : "" %>"
                               required
                               minlength="3"
                               maxlength="100"
                               class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition"
                               placeholder="Ingrese el nombre de la tarea">
                        <p class="mt-1 text-sm text-gray-500">Mínimo 3 caracteres</p>
                    </div>

                    <!-- Descripción -->
                    <div>
                        <label for="descripcion" class="block text-sm font-medium text-gray-700 mb-2">
                            Descripción
                        </label>
                        <textarea id="descripcion" 
                                  name="descripcion" 
                                  rows="3"
                                  maxlength="100"
                                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition"
                                  placeholder="Describa la tarea (opcional)"><%= tarea != null ? tarea.getDescripcion() : "" %></textarea>
                        <p class="mt-1 text-sm text-gray-500">Máximo 100 caracteres</p>
                    </div>

                    <!-- Unidad de Medida -->
                    <div>
                        <label for="unidadMedida" class="block text-sm font-medium text-gray-700 mb-2">
                            Unidad de Medida <span class="text-red-500">*</span>
                        </label>
                        <select id="unidadMedida" 
                                name="unidadMedida" 
                                required
                                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary focus:border-transparent transition">
                            <option value="">Seleccione una unidad</option>
                            <option value="m2" <%= tarea != null && "m2".equals(tarea.getUnidadMedida()) ? "selected" : "" %>>Metro cuadrado (m²)</option>
                            <option value="ml" <%= tarea != null && "ml".equals(tarea.getUnidadMedida()) ? "selected" : "" %>>Metro lineal (ml)</option>
                            <option value="unidad" <%= tarea != null && "unidad".equals(tarea.getUnidadMedida()) ? "selected" : "" %>>Unidad</option>
                            <option value="hora" <%= tarea != null && "hora".equals(tarea.getUnidadMedida()) ? "selected" : "" %>>Hora</option>
                            <option value="kg" <%= tarea != null && "kg".equals(tarea.getUnidadMedida()) ? "selected" : "" %>>Kilogramo (kg)</option>
                        </select>
                        <p class="mt-1 text-sm text-gray-500">Define cómo se medirá la producción</p>
                    </div>

                    <!-- Información sobre unidades -->
                    <div class="bg-blue-50 border-l-4 border-blue-400 p-4 rounded">
                        <div class="flex">
                            <div class="flex-shrink-0">
                                <svg class="h-5 w-5 text-blue-400" viewBox="0 0 20 20" fill="currentColor">
                                    <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd"/>
                                </svg>
                            </div>
                            <div class="ml-3">
                                <h3 class="text-sm font-medium text-blue-800">Información sobre unidades</h3>
                                <div class="mt-2 text-sm text-blue-700">
                                    <ul class="list-disc list-inside space-y-1">
                                        <li><strong>m² (metro cuadrado):</strong> Para trabajos de superficie (pintura, losetas)</li>
                                        <li><strong>ml (metro lineal):</strong> Para trabajos lineales (tuberías, cercas)</li>
                                        <li><strong>Unidad:</strong> Para elementos contables (ventanas, puertas)</li>
                                        <li><strong>Hora:</strong> Para trabajos por tiempo (supervisión, mantenimiento)</li>
                                        <li><strong>kg (kilogramo):</strong> Para materiales por peso (cemento, varillas)</li>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>                    
                </div>

                <!-- Botones -->
                <div class="mt-8 flex items-center justify-end space-x-4">
                    <a href="<%= request.getContextPath() %>/campo/tareas" 
                       class="px-6 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition font-medium">
                        Cancelar
                    </a>
                    <button type="submit" 
                            class="px-6 py-2 bg-primary text-white rounded-lg hover:bg-blue-800 transition font-medium flex items-center">
                        <svg class="h-5 w-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <% if (isEdit) { %>
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                            <% } else { %>
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                            <% } %>
                        </svg>
                        <%= isEdit ? "Actualizar Tarea" : "Crear Tarea" %>
                    </button>
                </div>
            </form>
        </div>
    </div>

    <script>
        // Validación del formulario
        document.getElementById('tareaForm').addEventListener('submit', function(e) {
            // Validar nombre
            const nombre = document.getElementById('nombre').value;
            if (nombre.length < 3) {
                e.preventDefault();
                alert('El nombre debe tener al menos 3 caracteres.');
                document.getElementById('nombre').focus();
                return false;
            }
            
            // Validar descripción
            const descripcion = document.getElementById('descripcion').value;
            if (descripcion.length > 100) {
                e.preventDefault();
                alert('La descripción no puede tener más de 100 caracteres.');
                document.getElementById('descripcion').focus();
                return false;
            }
            
            // Validar unidad de medida
            const unidadMedida = document.getElementById('unidadMedida').value;
            if (!unidadMedida) {
                e.preventDefault();
                alert('Debe seleccionar una unidad de medida.');
                document.getElementById('unidadMedida').focus();
                return false;
            }
            
            return true;
        });

        // Validación en tiempo real del nombre
        document.getElementById('nombre').addEventListener('input', function() {
            const nombre = this.value;
            const feedback = document.createElement('div');
            
            // Remover feedback anterior si existe
            const oldFeedback = this.parentElement.querySelector('.validation-feedback');
            if (oldFeedback) {
                oldFeedback.remove();
            }
            
            if (nombre.length >= 3) {
                feedback.className = 'validation-feedback mt-1 text-sm text-green-600';
                feedback.textContent = '✓ Nombre válido';
                this.parentElement.appendChild(feedback);
                this.classList.add('border-green-500');
                this.classList.remove('border-red-500');
            } else if (nombre.length > 0) {
                feedback.className = 'validation-feedback mt-1 text-sm text-red-600';
                feedback.textContent = `⚠️ Mínimo 3 caracteres (${nombre.length}/3)`;
                this.parentElement.appendChild(feedback);
                this.classList.add('border-red-500');
                this.classList.remove('border-green-500');
            } else {
                this.classList.remove('border-green-500', 'border-red-500');
            }
        });

        // Contador de caracteres para descripción
        document.getElementById('descripcion').addEventListener('input', function() {
            const descripcion = this.value;
            const maxLength = 100;
            const feedback = document.createElement('div');
            
            // Remover feedback anterior si existe
            const oldFeedback = this.parentElement.querySelector('.validation-feedback');
            if (oldFeedback) {
                oldFeedback.remove();
            }
            
            if (descripcion.length > maxLength) {
                feedback.className = 'validation-feedback mt-1 text-sm text-red-600';
                feedback.textContent = `⚠️ Máximo ${maxLength} caracteres (${descripcion.length}/${maxLength})`;
                this.parentElement.appendChild(feedback);
                this.classList.add('border-red-500');
                this.classList.remove('border-green-500');
            } else if (descripcion.length > 0) {
                feedback.className = 'validation-feedback mt-1 text-sm text-gray-600';
                feedback.textContent = `${descripcion.length}/${maxLength} caracteres`;
                this.parentElement.appendChild(feedback);
                this.classList.remove('border-red-500', 'border-green-500');
            } else {
                this.classList.remove('border-red-500', 'border-green-500');
            }
        });
    </script>
</body>
</html>