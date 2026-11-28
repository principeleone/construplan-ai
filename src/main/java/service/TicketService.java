package service;

import model.Ticket;

public interface TicketService {
	
	
	Ticket crearTicket(int idRegistro, int idEmpleado, String motivo);
	
	boolean asignarResolutor(int idTicket, int idResolutor);
	
	boolean resolverTicket(int idTicket, String respuesta, int idResolutor);
	
	boolean cambiarEstado(int idTicket, String nuevoEstado);
	
	void listarTicketsAbiertos();
	
	void listarPorEmpleado(int idEmpleado);
	
	void notificarTicketCreado(Ticket ticket);
	
}
