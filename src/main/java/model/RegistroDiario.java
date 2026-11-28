package model;

import java.time.Duration;
import java.time.LocalTime;

public class RegistroDiario {

	private int idRegistro;
	private AsignacionTarea asignacion;
	private LocalTime horaInicio;
	private LocalTime horaFin;
	private double produccionReal;
	private double horasBase;
	private double horasExtra;
	private double jornadaBaseDia;
	private EstadoRegistro estado;

	public int getIdRegistro() {
		return idRegistro;
	}

	public void setIdRegistro(int idRegistro) {
		this.idRegistro = idRegistro;
	}

	public AsignacionTarea getAsignacion() {
		return asignacion;
	}

	public void setAsignacion(AsignacionTarea asignacion) {
		this.asignacion = asignacion;
	}

	public LocalTime getHoraInicio() {
		return horaInicio;
	}

	public void setHoraInicio(LocalTime horaInicio) {
		this.horaInicio = horaInicio;
	}

	public LocalTime getHoraFin() {
		return horaFin;
	}

	public void setHoraFin(LocalTime horaFin) {
		this.horaFin = horaFin;
	}

	public double getProduccionReal() {
		return produccionReal;
	}

	public void setProduccionReal(double produccionReal) {
		this.produccionReal = produccionReal;
	}

	public double getHorasBase() {
		return horasBase;
	}

	public void setHorasBase(double horasBase) {
		this.horasBase = horasBase;
	}

	public double getHorasExtra() {
		return horasExtra;
	}

	public void setHorasExtra(double horasExtra) {
		this.horasExtra = horasExtra;
	}

	public EstadoRegistro getEstado() {
		return estado;
	}

	public void setEstado(EstadoRegistro estado) {
		this.estado = estado;
	}
	
	public void setJornadaBaseDia(double jornadaBaseDia) {
		
		this.jornadaBaseDia = jornadaBaseDia;
		
	}
	
	public double getJornadaBaseDia() {
		
		return jornadaBaseDia;
		
	}
	
	public double getHorasTrabajadas() {
	    if (horaInicio == null || horaFin == null) return 0;
	    return Duration.between(
	        horaInicio,
	        horaFin
	    ).toMinutes() / 60.0;
	}

}
