package service.impl;

import java.util.List;

import dao.factory.DAOFactory;
import dao.interfaces.MetaDAO;
import dao.interfaces.UsuarioDAO;
import model.Meta;
import service.MetaService;

public class MetaServiceImpl implements MetaService {
	private final DAOFactory daoFactory;
	private final MetaDAO metaDAO;
	
	public MetaServiceImpl() {
		this.daoFactory = DAOFactory.getFactory(DAOFactory.MYSQL);
		this.metaDAO = daoFactory.getMetaDAO();
	}


	@Override
	public List<Meta> listarTodas() {
		
		return metaDAO.listarTodas();
	}

	@Override
	public boolean registrarMeta(Meta meta) {
		//Validaciones
		if (meta == null) {
			throw new IllegalArgumentException("Meta no puede ser nula");
		}
		if (meta.getCantidad() <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
		}
		
		if (meta.getHorasEquivalentes() <= 0) {
			throw new IllegalArgumentException("Las horas equivalentes deben ser mayores a cero");
		}
		
		return metaDAO.crear(meta);
	}

	@Override
	public boolean actualizarMeta(Meta meta) {
		return metaDAO.actualizar(meta);
	}

	@Override
	public boolean eliminarMeta(int idMeta) {
		return metaDAO.eliminar(idMeta);
	}

	@Override
	public Meta buscarMeta(int idMeta) {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public Meta obtenerPorId(int idTarea) {
		if (idTarea <= 0) {
			throw new IllegalArgumentException("El id de la tarea debe ser mayor a cero");
		}
		return metaDAO.buscarPorId(idTarea);
	}

}
