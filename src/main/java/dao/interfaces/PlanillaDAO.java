package dao.interfaces;

import java.time.LocalDate;
import java.util.List;

import model.Planilla;

public interface PlanillaDAO {
	  Planilla findById(int idPlanilla);

	    Planilla findByEmpleadoAndPeriodo(
	            int idEmpleado,
	            LocalDate inicio,
	            LocalDate fin
	    );

	    List<Planilla> findByEmpleado(int idEmpleado);

	    void save(Planilla planilla);

	    void updateTotales(Planilla planilla);
}
