package service.impl;

import java.util.List;

import dao.interfaces.TicketDAO;
import model.Ticket;
import service.TicketService;

public class TicketServiceImpl implements TicketService {

	@Override
	public Ticket crearTicket(int idRegistro, int idEmpleado, String motivo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean asignarResolutor(int idTicket, int idResolutor) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean resolverTicket(int idTicket, String respuesta, int idResolutor) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean cambiarEstado(int idTicket, String nuevoEstado) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void listarTicketsAbiertos() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void listarPorEmpleado(int idEmpleado) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void notificarTicketCreado(Ticket ticket) {
		// TODO Auto-generated method stub
		
	}



}
