package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.RolUsuario;
import model.Tarea;
import model.Usuario;
import service.TareaService;
import service.impl.TareaServiceImpl;

import java.io.IOException;
import java.util.List;

/**
 * Servlet implementation class TareaServlet
 */
@WebServlet("/campo/tareas")
public class TareaServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TareaService tareaService;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public TareaServlet() {
     tareaService = new TareaServiceImpl();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		
		
		// Verificar que sea CAMPO
		Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
		if (usuarioSesion.getRol() != RolUsuario.CAMPO && usuarioSesion.getRol() != RolUsuario.ADMIN) {
			response.sendRedirect(request.getContextPath() + usuarioSesion.getDashboardUrl());
			return;
		}
		
		
		String action = request.getParameter("action");

		try {
            if (action == null || action.equals("list")) {
                listarTareas(request, response);
				
            } else if (action.equals("new")) {
            
            	 mostrarFormularioCrear(request, response);
            	
            } else if (action.equals("edit")) {
            	 mostrarFormularioEditar(request, response);
            } else if (action.equals("delete")) {
            	 eliminarTarea(request, response);
               
            } else if (action.equals("toggle")) {
              
            } else {
            	listarTareas(request, response);
			
            }
        } catch (Exception e) {
            System.err.println("Error en UsuariosServlet: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Error al procesar la solicitud");
            listarTareas(request, response);
        }
	}

		private void eliminarTarea(HttpServletRequest request, HttpServletResponse response) throws IOException {
			int id = Integer.parseInt(request.getParameter("id"));
			
			try {
				boolean resultado = tareaService.eliminarTarea(id);
				
				if (resultado) {
					request.getSession().setAttribute("mensaje", "Tarea eliminada exitosamente");
				} else {
					request.getSession().setAttribute("error", "No se pudo eliminar la tarea");
				}			
			
			} catch (Exception e) {
				request.getSession().setAttribute("error", e.getMessage());		
			}
			response.sendRedirect(request.getContextPath() + "/campo/tareas");
		
	}

		private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
			  String idParam = request.getParameter("id");
			    if (idParam == null) {
			        response.sendRedirect(request.getContextPath() + "/campo/tareas");
			        return;
			    }
			    
			    int id;
			    try {
			        id = Integer.parseInt(idParam);
			    } catch (NumberFormatException e) {
			        response.sendRedirect(request.getContextPath() + "/campo/tareas");
			        return;
			    }
			    
			    Tarea tarea = tareaService.obtenerPorId(id);
		    	
		    	
		    	if (tarea == null) {
					request.setAttribute("error", "Tarea no encontrada");
					listarTareas(request, response);
					return;
				}
		    	
				request.setAttribute("tarea", tarea);
				request.setAttribute("action", "update");
				request.getRequestDispatcher("/WEB-INF/views/campo/tarea-form.jsp").forward(request, response);
		
	}

		private void mostrarFormularioCrear(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("action", "create"); 
		request.getRequestDispatcher("/WEB-INF/views/campo/tarea-form.jsp").forward(request, response);
		
	}
	private void listarTareas(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<Tarea> tareas = tareaService.listarTodas();
		System.out.println("tareas: ");
		System.out.println(tareas);
		request.setAttribute("tareas", tareas);
		request.getRequestDispatcher("/WEB-INF/views/campo/tareas.jsp").forward(request, response);
	}
		
        
        
		
		

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String action = request.getParameter("action");
		
		try {
			if ( action.equals("create")) {
				crearTarea(request, response);
				System.out.println("crear");
			} else if (action.equals("update")) {
				actualizarTarea(request, response);
				System.out.println("actualizar");
			} else {
				listarTareas(request, response);
			}
		} catch (Exception e) {
			 System.err.println("Error en POST UsuariosServlet: " + e.getMessage());
			e.printStackTrace();
			request.setAttribute("error",  e.getMessage());
			listarTareas(request, response);
		}
	}

	private void actualizarTarea(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 int id = Integer.parseInt(request.getParameter("id"));
			
		String nombre = request.getParameter("nombre");
		String descripcion = request.getParameter("descripcion");
		String unidadMedida = request.getParameter("unidadMedida");
		
		try {
			Tarea tarea = tareaService.obtenerPorId(id);
			if (tarea == null) {
				request.setAttribute("error", "Tarea no encontrada");
				listarTareas(request, response);
				return;
			}
			
			tarea.setNombre(nombre);
			tarea.setDescripcion(descripcion);
			tarea.setUnidadMedida(unidadMedida);
			
			boolean actualizado = tareaService.actualizarTarea(tarea);
			
			if (actualizado) {
				request.getSession().setAttribute("mensaje", "Tarea actualizada exitosamente");
				response.sendRedirect(request.getContextPath() + "/campo/tareas");
			} else {
				request.setAttribute("error", "No se pudo actualizar la tarea");
				request.setAttribute("tarea", tarea);
				request.setAttribute("action", "update");
				request.getRequestDispatcher("/WEB-INF/views/campo/tarea-form.jsp").forward(request, response);
			}
		
	        } catch (IllegalArgumentException | IllegalStateException e) {
	        	request.setAttribute("error", e.getMessage());
	        	request.setAttribute("action", "update");
	        	request.getRequestDispatcher("/WEB-INF/views/campo/tarea-form.jsp").forward(request, response);
	        }
		
	}

	private void crearTarea(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String nombre = request.getParameter("nombre");
		String descripcion = request.getParameter("descripcion");
		String unidadMedida = request.getParameter("unidadMedida");		
		
		try {
			
		Tarea tarea = new Tarea();
		tarea.setNombre(nombre);
		tarea.setDescripcion(descripcion);
		tarea.setUnidadMedida(unidadMedida);		
		
			
			boolean creado = tareaService.registrarTarea(tarea);
			
			if (creado) {
				
				request.getSession().setAttribute("mensaje", "Tarea creada exitosamente");
				response.sendRedirect(request.getContextPath() + "/campo/tareas");
			} else {
				request.setAttribute("error", "No se pudo crear la tarea");
				
				request.setAttribute("tarea", tarea);
				request.setAttribute("action", "create");
				request.getRequestDispatcher("/WEB-INF/views/campo/tarea-form.jsp").forward(request, response);
			}
			
			
		} catch(IllegalArgumentException | IllegalStateException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("action", "create");
			request.getRequestDispatcher("/WEB-INF/views/campo/tarea-form.jsp").forward(request, response);
		}
		
		
	}

}
