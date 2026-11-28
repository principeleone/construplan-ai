package dao.interfaces;

import java.util.List;

import model.Ticket;

public interface TicketDAO {
	 Ticket findById(int idTicket);

	    List<Ticket> findByRegistro(int idRegistro);

	    List<Ticket> findPendientes();

	    void save(Ticket ticket);

	    void updateEstado(int idTicket, String estado, String respuesta);
}
