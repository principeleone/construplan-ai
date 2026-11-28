package model;

import java.time.LocalDate;

public class Sueldo {
	private int idSueldo;
    private Empleado empleado;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double sueldo;
    private TipoSueldo periodo;
	public int getIdSueldo() {
		return idSueldo;
	}
	public void setIdSueldo(int idSueldo) {
		this.idSueldo = idSueldo;
	}
	public Empleado getEmpleado() {
		return empleado;
	}
	public void setEmpleado(Empleado empleado) {
		this.empleado = empleado;
	}
	public LocalDate getFechaInicio() {
		return fechaInicio;
	}
	public void setFechaInicio(LocalDate fechaInicio) {
		this.fechaInicio = fechaInicio;
	}
	public LocalDate getFechaFin() {
		return fechaFin;
	}
	public void setFechaFin(LocalDate fechaFin) {
		this.fechaFin = fechaFin;
	}
	public double getSueldo() {
		return sueldo;
	}
	public void setSueldo(double sueldo) {
		this.sueldo = sueldo;
	}
	public TipoSueldo getPeriodo() {
		return periodo;
	}
	public void setPeriodo(TipoSueldo periodo) {
		this.periodo = periodo;
	}
    
    
}
