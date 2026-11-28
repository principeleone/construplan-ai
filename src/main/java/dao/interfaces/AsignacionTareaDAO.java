package dao.interfaces;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import model.AsignacionTarea;

public interface AsignacionTareaDAO {
	AsignacionTarea buscarPorId(int idAsignacion);
    List<AsignacionTarea> listarPorEmpleado(int idEmpleado, Date fechaInicio, Date fechaFin);
    List<AsignacionTarea> listarPorProyecto(int idProyecto, Date fecha);
    boolean crear(AsignacionTarea asignacion);
    boolean actualizar(AsignacionTarea asignacion);
    boolean eliminar(int idAsignacion);
}
