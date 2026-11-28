package dao.factory;

import dao.interfaces.EmpleadoDAO;
import dao.interfaces.MetaDAO;
import dao.interfaces.TareaDAO;
import dao.interfaces.UsuarioDAO;
import dao.mysql.EmpleadoDAOImpl;
import dao.mysql.MetaDAOImpl;
import dao.mysql.TareaDAOImpl;
import dao.mysql.UsuarioDAOImpl;

public class MySQLDAOFactory extends DAOFactory {

	@Override
	public UsuarioDAO getUsuarioDAO() {
		return new UsuarioDAOImpl();
	}

	@Override
	public EmpleadoDAO getEmpleadoDAO() {
		return new EmpleadoDAOImpl();
	}

	@Override
	public TareaDAO getTareaDAO() {
		return new TareaDAOImpl();
	}

	@Override
	public MetaDAO getMetaDAO() {
		
		return new MetaDAOImpl();
	}

}
