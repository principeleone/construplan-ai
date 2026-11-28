package model;

import java.time.LocalDate;

public class Planilla {
	 private int idPlanilla;
	    private Empleado empleado;
	    private LocalDate fechaInicio;
	    private LocalDate fechaFin;
	    private double totalHorasBase;
	    private double totalHorasExtra;
	    private double totalPago;
	    private String estado;
		public int getIdPlanilla() {
			return idPlanilla;
		}
		public void setIdPlanilla(int idPlanilla) {
			this.idPlanilla = idPlanilla;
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
		public double getTotalHorasBase() {
			return totalHorasBase;
		}
		public void setTotalHorasBase(double totalHorasBase) {
			this.totalHorasBase = totalHorasBase;
		}
		public double getTotalHorasExtra() {
			return totalHorasExtra;
		}
		public void setTotalHorasExtra(double totalHorasExtra) {
			this.totalHorasExtra = totalHorasExtra;
		}
		public double getTotalPago() {
			return totalPago;
		}
		public void setTotalPago(double totalPago) {
			this.totalPago = totalPago;
		}
		public String getEstado() {
			return estado;
		}
		public void setEstado(String estado) {
			this.estado = estado;
		}
	    
	    
}
