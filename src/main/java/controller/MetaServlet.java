package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Meta;
import model.RolUsuario;
import model.Tarea;
import model.Usuario;
import service.MetaService;
import service.TareaService;
import service.impl.MetaServiceImpl;
import service.impl.TareaServiceImpl;

import java.io.IOException;
import java.util.List;

/**
 * Servlet implementation class MetaServlet
 */
@WebServlet("/campo/metas")
public class MetaServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private MetaService metaService;
	private TareaService tareaService;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public MetaServlet() {
		metaService = new MetaServiceImpl();
		tareaService = new TareaServiceImpl();
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();

		// Verificar que sea CAMPO
		Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
		if (usuarioSesion.getRol() != RolUsuario.CAMPO && usuarioSesion.getRol() != RolUsuario.ADMIN) {
			response.sendRedirect(request.getContextPath() + usuarioSesion.getDashboardUrl());
			return;
		}

		String action = request.getParameter("action");

		try {
			if (action == null || action.equals("list")) {
				System.out.println("listar");
				listarMetas(request, response);
			} else if (action.equals("new")) {
				mostrarFormularioCrear(request, response);
			} else if (action.equals("edit")) {
				mostrarFormularioEditar(request, response);
			} else if (action.equals("delete")) {
				 eliminarMeta(request, response);
			} else {
				listarMetas(request, response);
			}
		} catch (Exception e) {
			session.setAttribute("error", "Error: " + e.getMessage());
			e.printStackTrace();
			request.setAttribute("error", "Error al procesar la solicitud");
			listarMetas(request, response);
		}
	}

	private void eliminarMeta(HttpServletRequest request, HttpServletResponse response) throws IOException {
		int id = Integer.parseInt(request.getParameter("id"));
		
		try {
			boolean eliminado = metaService.eliminarMeta(id);
			if (eliminado) {
				request.getSession().setAttribute("mensaje", "Meta eliminada exitosamente");
				
			} else {
				request.setAttribute("error", "No se pudo eliminar la meta");
			
			}
		} catch (Exception e) {
			request.getSession().setAttribute("error", e.getMessage());
		}
		response.sendRedirect(request.getContextPath() + "/campo/metas");
		
		
	}

	private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String idMetaParam = request.getParameter("id");
		System.out.println("idMetaParam: " + idMetaParam);
		int idMeta = Integer.parseInt(idMetaParam);
		Meta meta = metaService.obtenerPorId(idMeta);

		if (meta == null) {
			request.setAttribute("error", "Meta no encontrada");
			listarMetas(request, response);
			return;
		}

		Tarea tareaSeleccionada = tareaService.obtenerPorId(meta.getTarea().getIdTarea());

		// Cargar tareas
		List<Tarea> tareas = tareaService.listarTodas();

		request.setAttribute("isEdit", true);
		request.setAttribute("meta", meta);
		request.setAttribute("tareas", tareas);
		request.setAttribute("tareaSeleccionada", tareaSeleccionada);		
		request.setAttribute("action", "update");	
	

		request.getRequestDispatcher("/WEB-INF/views/campo/meta-form.jsp").forward(request, response);

	}

	private void mostrarFormularioCrear(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String idTareaParam = request.getParameter("idTarea");
		Tarea tareaSeleccionada = null;

		if (idTareaParam != null) {
			int idTarea = Integer.parseInt(idTareaParam);

			tareaSeleccionada = tareaService.obtenerPorId(idTarea);
		}

		// Cargar tareas
		List<Tarea> tareas = tareaService.listarTodas();
		request.setAttribute("tareas", tareas);
		request.setAttribute("tareaSeleccionada", tareaSeleccionada);

		request.setAttribute("action", "create");

		request.getRequestDispatcher("/WEB-INF/views/campo/meta-form.jsp").forward(request, response);
	}

	private void listarMetas(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		System.out.println("listar metas");
		List<Meta> metas = metaService.listarTodas();
		request.setAttribute("metas", metas);

		request.getRequestDispatcher("/WEB-INF/views/campo/metas.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String action = request.getParameter("action");
		System.out.println("action Post: " + action);
		try {
			if (action.equals("create")) {
				crearMeta(request, response);
			} else if (action.equals("update")) {
				actualizarMeta(request, response);
			} else {
				listarMetas(request, response);
			}
		} catch (Exception e) {
			System.err.println("Error en POST MetasServlet: " + e.getMessage());
			e.printStackTrace();
			request.setAttribute("error", e.getMessage());
			listarMetas(request, response);
		}
	}

	private void actualizarMeta(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		    
		int idMeta = Integer.parseInt(request.getParameter("id"));

		double cantidad = Double.parseDouble(request.getParameter("cantidad"));
		double horasEquivalentes = Double.parseDouble(request.getParameter("horasEquivalentes"));
		boolean esLibre = Boolean.parseBoolean(request.getParameter("esLibre"));

		try {
			Meta meta = metaService.obtenerPorId(idMeta);
			if (meta == null) {
				request.setAttribute("error", "Meta no encontrada");
				listarMetas(request, response);
				return;
			}
			Tarea tarea = tareaService.obtenerPorId(Integer.parseInt(request.getParameter("idTarea")));
			meta.setTarea(tarea);
			meta.setCantidad(cantidad);
			meta.setHorasEquivalentes(horasEquivalentes);
			meta.setLibre(esLibre);

			boolean actualizado = metaService.actualizarMeta(meta);

			if (actualizado) {
				request.getSession().setAttribute("mensaje", "Meta actualizada exitosamente");
				response.sendRedirect(request.getContextPath() + "/campo/metas");
			} else {
				request.setAttribute("error", "No se pudo actualizar la meta");
				request.setAttribute("meta", meta);
				request.setAttribute("tareas", tareaService.listarTodas());
				request.setAttribute("tareaSeleccionada", tarea);
				request.setAttribute("isEdit", true);
				request.setAttribute("action", "update");
				request.getRequestDispatcher("/WEB-INF/views/campo/meta-form.jsp").forward(request, response);
			}

		} catch (IllegalArgumentException | IllegalStateException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("action", "update");
			request.getRequestDispatcher("/WEB-INF/views/campo/meta-form.jsp").forward(request, response);
		}
	}

	private void crearMeta(HttpServletRequest request, HttpServletResponse response) throws Exception {
		System.out.println("crear meta");

		Meta meta = new Meta();

		int idTarea = Integer.parseInt(request.getParameter("idTarea"));
		double cantidad = Double.parseDouble(request.getParameter("cantidad"));
		double horasEquivalentes = Double.parseDouble(request.getParameter("horasEquivalentes"));
		boolean esLibre = Boolean.parseBoolean(request.getParameter("esLibre"));

		Tarea tarea = tareaService.obtenerPorId(idTarea);
		if (tarea == null) {
			throw new Exception("Tarea no encontrada");
		}

		// Validar valores
		if (cantidad <= 0) {
			throw new Exception("La cantidad debe ser mayor a cero");
		}

		if (horasEquivalentes <= 0) {
			throw new Exception("Las horas equivalentes deben ser mayores a cero");
		}

		try {
			meta.setTarea(tarea);
			meta.setCantidad(cantidad);
			meta.setHorasEquivalentes(horasEquivalentes);
			meta.setLibre(esLibre);

			System.out.println("Registrar meta: " + meta);

			boolean creado = metaService.registrarMeta(meta);

			System.out.println("Meta creada: " + creado);

			if (creado) {
				request.getSession().setAttribute("mensaje", "Meta creada exitosamente");
				response.sendRedirect(request.getContextPath() + "/campo/metas");
			} else {
				request.setAttribute("error", "No se pudo crear la meta");

				request.setAttribute("meta", meta);
				request.setAttribute("action", "create");
				request.getRequestDispatcher("/WEB-INF/views/campo/meta-form.jsp").forward(request, response);
			}

		} catch (IllegalArgumentException | IllegalStateException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("meta", meta);
			request.setAttribute("action", "create");
			request.getRequestDispatcher("/WEB-INF/views/campo/meta-form.jsp").forward(request, response);
		}

	}

}
