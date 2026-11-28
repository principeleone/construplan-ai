package dao.interfaces;

import java.util.List;

import model.Proyecto;

public interface ProyectoDAO {
	Proyecto findById(int idProyecto);

    List<Proyecto> findActivos();

    void save(Proyecto proyecto);

    void update(Proyecto proyecto);
}
