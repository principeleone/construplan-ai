package service;

import java.util.List;

import model.Tarea;
import model.Usuario;

public interface TareaService {
    List<Tarea> listarTodas();
    Tarea obtenerPorId(int id);

    boolean registrarTarea(Tarea tarea);

    boolean actualizarTarea(Tarea tarea);
    boolean eliminarTarea(int id);
    List<Tarea> buscarPorNombre(String nombre);
}
