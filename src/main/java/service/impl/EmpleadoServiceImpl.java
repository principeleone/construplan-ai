package service.impl;

import java.util.List;

import model.Empleado;
import model.Sueldo;
import service.EmpleadoService;

public class EmpleadoServiceImpl implements EmpleadoService {

	@Override
	public Empleado crear(Empleado empleado) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Empleado obtenerPorId(int id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Empleado> listarTodos() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean actualizar(Empleado empleado) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean eliminar(int id) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean activarDesactivar(int id) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Empleado crearEmpleadoSinUsuario(Empleado empleado) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Empleado crearEmpleadoConUsuario(Empleado empleado, String username, String password) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean asignarUsuarioAEmpleado(int idEmpleado, String username, String password) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public List<Empleado> listarEmpleadosSinUsuario() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Empleado> listarEmpleadosConUsuario() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean actualizarCategoria(int idEmpleado, String nuevaCategoria) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean asignarSueldo(int idEmpleado, Sueldo sueldo) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Sueldo obtenerSueldoActivo(int idEmpleado) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Sueldo> listarHistorialSueldos(int idEmpleado) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Empleado buscarPorDni(String dni) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Empleado buscarPorIdUsuario(int idUsuario) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Empleado> buscarPorCategoria(String categoria) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Empleado> listarActivos() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Empleado> listarInactivos() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int contarEmpleados() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int contarEmpleadosActivos() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int contarEmpleadosSinUsuario() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int contarEmpleadosConUsuario() {
		// TODO Auto-generated method stub
		return 0;
	}

}
