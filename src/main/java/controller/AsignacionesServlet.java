package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AsignacionTarea;
import model.RolUsuario;
import model.Tarea;
import model.Usuario;
import service.AsignacionTareaService;
import service.TareaService;
import service.impl.AsignacionTareaServiceImpl;
import service.impl.TareaServiceImpl;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Servlet implementation class AsignacionesServlet
 */
@WebServlet("/campo/asignaciones")
public class AsignacionesServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private AsignacionTareaService asignacionService;
	private TareaService tareaService;
	private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AsignacionesServlet() {
      asignacionService = new AsignacionTareaServiceImpl();
	  tareaService = new TareaServiceImpl();
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
HttpSession session = request.getSession(false);
		
		
		
	}

	private void listarAsignaciones(HttpServletRequest request, HttpServletResponse response,Usuario usuario) {
		

	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
