package service;

public interface AsignacionTareaService {

	public boolean asignarTarea(int idEmpleado, int idTarea);
	
	public boolean desasignarTarea(int idEmpleado, int idTarea);
	
	public boolean finalizarTarea(int idEmpleado, int idTarea);
	
	public boolean cancelarTarea(int idEmpleado, int idTarea);
	
	public boolean reasignarTarea(int idEmpleado, int idTarea);
	

}
