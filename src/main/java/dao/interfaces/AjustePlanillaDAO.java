package dao.interfaces;

import java.util.List;

import model.AjustePlanilla;

public interface AjustePlanillaDAO {
	 List<AjustePlanilla> findByPlanilla(int idPlanilla);

	    void save(AjustePlanilla ajuste);
}
