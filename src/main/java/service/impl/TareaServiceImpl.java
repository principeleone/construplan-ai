package service.impl;

import java.util.List;

import dao.factory.DAOFactory;
import dao.interfaces.TareaDAO;
import dao.interfaces.UsuarioDAO;
import model.Tarea;
import service.TareaService;

public class TareaServiceImpl implements TareaService {
	private final DAOFactory daoFactory;
	private final TareaDAO tareaDAO;

	
	public TareaServiceImpl() {
		this.daoFactory = DAOFactory.getFactory(DAOFactory.MYSQL);
		this.tareaDAO = daoFactory.getTareaDAO();
	
	}

	@Override
	public List<Tarea> listarTodas() {
		
		return tareaDAO.listarTodos();
			
	}

	@Override
	public Tarea obtenerPorId(int id) {
		 if (id <= 0) {
	            throw new IllegalArgumentException("ID de tarea inválido");
	        }
	        return tareaDAO.buscarPorId(id);
	}

	

	@Override
	public boolean actualizarTarea(Tarea tarea) {
		return tareaDAO.actualizar(tarea);

	}

	@Override
	public boolean eliminarTarea(int id) {
		return tareaDAO.eliminar(id);

	}

	@Override
	public List<Tarea> buscarPorNombre(String nombre) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean registrarTarea(Tarea tarea) {
		// Validaciones
        if (tarea == null) {
			throw new IllegalArgumentException("La tarea no puede ser nula");
         
        }
        
        if (tarea.getNombre() == null || tarea.getNombre().trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre de la tarea es requerido");
        }
		
		if (tarea.getNombre().length() < 4) {
			throw new IllegalArgumentException("El nombre de la tarea debe tener al menos 4 caracteres");
		}
		
		
		if (tarea.getUnidadMedida() == null || tarea.getUnidadMedida().trim().isEmpty()) {
			throw new IllegalArgumentException("La unidad de medida de la tarea es requerida");
		}
       
        
        // Verificar si el nombre
       // if (tareaDAO.existeName(tarea.getNombre())) {
       //     throw new IllegalStateException("El nombre de usuario ya existe");
     //   }
              
        
        return tareaDAO.crear(tarea);
	}

}
