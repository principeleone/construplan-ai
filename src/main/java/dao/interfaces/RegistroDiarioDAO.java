package dao.interfaces;

import java.time.LocalDate;
import java.util.List;

import model.RegistroDiario;

public interface RegistroDiarioDAO {
	  RegistroDiario findById(int idRegistro);

	    RegistroDiario findByAsignacion(int idAsignacion);
	    
	    List<RegistroDiario> findLastByEmpleado(int idEmpleado, int limite);

	    List<RegistroDiario> findByEmpleadoAndRango(
	            int idEmpleado,
	            LocalDate fechaInicio,
	            LocalDate fechaFin
	    );

	    List<RegistroDiario> findPendientesByProyecto(int idProyecto);

	    void save(RegistroDiario registro);

	    void update(RegistroDiario registro);

	    void updateEstado(int idRegistro, String estado);
}
