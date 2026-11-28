package dao.factory;

import dao.interfaces.EmpleadoDAO;
import dao.interfaces.MetaDAO;
import dao.interfaces.TareaDAO;
import dao.interfaces.UsuarioDAO;

public abstract class DAOFactory {

	public static final int MYSQL = 1;
	// public static final int POSTGRES = 2;

	public static DAOFactory getFactory(int dbType) {
		switch (dbType) {
		case MYSQL:
			return new MySQLDAOFactory();

		default:
			throw new IllegalArgumentException("Motor de BD no soportado");
		}
	}

	public static DAOFactory getFactory() {
		return getFactory(MYSQL);
	}

	public abstract UsuarioDAO getUsuarioDAO();

	public abstract EmpleadoDAO getEmpleadoDAO();
	
	public abstract TareaDAO getTareaDAO();
	
	public abstract MetaDAO getMetaDAO();
}
