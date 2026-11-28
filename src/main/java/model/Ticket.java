package model;

import java.time.LocalDate;

public class Ticket {
	private int idTicket;
    private RegistroDiario registro;
    private LocalDate fechaCreacion;
    private String motivo;
    private String estado;
    private String respuesta;
	public int getIdTicket() {
		return idTicket;
	}
	public void setIdTicket(int idTicket) {
		this.idTicket = idTicket;
	}
	public RegistroDiario getRegistro() {
		return registro;
	}
	public void setRegistro(RegistroDiario registro) {
		this.registro = registro;
	}
	public LocalDate getFechaCreacion() {
		return fechaCreacion;
	}
	public void setFechaCreacion(LocalDate fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}
	public String getMotivo() {
		return motivo;
	}
	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public String getRespuesta() {
		return respuesta;
	}
	public void setRespuesta(String respuesta) {
		this.respuesta = respuesta;
	}
    
    
}
