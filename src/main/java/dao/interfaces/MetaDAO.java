package dao.interfaces;

import java.util.List;

import model.Meta;

public interface MetaDAO {
	 Meta buscarPorId(int idMeta);
	    List<Meta> listarPorTarea(int idTarea);
	    List<Meta> listarTodas();
	    boolean crear(Meta meta);
	    boolean actualizar(Meta meta);
	    boolean eliminar(int idMeta);
}
