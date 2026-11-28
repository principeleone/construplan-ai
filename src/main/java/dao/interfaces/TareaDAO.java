package dao.interfaces;

import java.util.List;

import model.Tarea;

public interface TareaDAO {
	  Tarea buscarPorId(int idTarea);
	    List<Tarea> listarTodos();
	    List<Tarea> listarActivos();
	    boolean crear(Tarea tarea);
	    boolean actualizar(Tarea tarea);
	    boolean eliminar(int idTarea );
}
