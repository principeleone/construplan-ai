package dao.interfaces;

import java.util.List;

import model.PlanillaDetalle;

public interface PlanillaDetalleDAO {
	 List<PlanillaDetalle> findByPlanilla(int idPlanilla);

	    void save(PlanillaDetalle detalle);
}
