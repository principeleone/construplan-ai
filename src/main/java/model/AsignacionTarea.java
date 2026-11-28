package model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalTime;

public class AsignacionTarea {
	private int idAsignacion;
    private Empleado empleado;
    private Usuario asignador; // Ing. de Campo
    private Proyecto proyecto;
    private Meta meta;
    private LocalDate fecha;
	private Modalidad modalidad;
	private LocalTime horaMetaCompletada ;
	public int getIdAsignacion() {
		return idAsignacion;
	}
	public void setIdAsignacion(int idAsignacion) {
		this.idAsignacion = idAsignacion;
	}
	public Empleado getEmpleado() {
		return empleado;
	}
	public void setEmpleado(Empleado empleado) {
		this.empleado = empleado;
	}
	public Usuario getAsignador() {
		return asignador;
	}
	public void setAsignador(Usuario asignador) {
		this.asignador = asignador;
	}
	public Proyecto getProyecto() {
		return proyecto;
	}
	public void setProyecto(Proyecto proyecto) {
		this.proyecto = proyecto;
	}
	public Meta getMeta() {
		return meta;
	}
	public void setMeta(Meta meta) {
		this.meta = meta;
	}
	public LocalDate getFecha() {
		return fecha;
	}
	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}
    public void setModalidad(Modalidad modalidad) {
		this.modalidad = modalidad;
	}
	public Modalidad getModalidad() {
		return modalidad;
	}
	public LocalTime getHoraMetaCompletada() {
		return horaMetaCompletada;
	}
	public void setHoraMetaCompletada(LocalTime horaMetaCompletada) {
		this.horaMetaCompletada = horaMetaCompletada;
	}
    
}
