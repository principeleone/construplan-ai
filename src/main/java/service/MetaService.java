package service;

import java.util.List;

import model.Meta;


public interface MetaService {
	 List<Meta> listarTodas();
	 Meta obtenerPorId(int idTarea);

	public boolean registrarMeta(Meta meta);
	public boolean actualizarMeta(Meta meta);	
	public boolean eliminarMeta(int idMeta);	
	public Meta buscarMeta(int idMeta);
	
	
}
