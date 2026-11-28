package dao.interfaces;

import java.util.List;

import model.Empleado;

public interface EmpleadoDAO {
	  Empleado findById(int idEmpleado);

	    Empleado findByUsuarioId(int idUsuario);

	    List<Empleado> findAllActivos();

	    boolean save(Empleado empleado);

	    boolean update(Empleado empleado);

	    boolean changeEstado(int idEmpleado, boolean activo);
}
