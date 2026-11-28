package dao.interfaces;

import java.time.LocalDate;
import java.util.List;

import model.Sueldo;

public interface SueldoDAO {
	  Sueldo findSueldoVigente(int idEmpleado, LocalDate fecha);

	    List<Sueldo> findHistorial(int idEmpleado);

	    void save(Sueldo sueldo);
}
