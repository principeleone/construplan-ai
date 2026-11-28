package model;

import java.time.LocalDate;

public class PlanillaDetalle {
	 private int idDetalle;
	    private Planilla planilla;
	    private LocalDate fecha;
	    private double horasBase;
	    private double horasExtra;
	    private double pagoDia;
		public int getIdDetalle() {
			return idDetalle;
		}
		public void setIdDetalle(int idDetalle) {
			this.idDetalle = idDetalle;
		}
		public Planilla getPlanilla() {
			return planilla;
		}
		public void setPlanilla(Planilla planilla) {
			this.planilla = planilla;
		}
		public LocalDate getFecha() {
			return fecha;
		}
		public void setFecha(LocalDate fecha) {
			this.fecha = fecha;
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
		public double getPagoDia() {
			return pagoDia;
		}
		public void setPagoDia(double pagoDia) {
			this.pagoDia = pagoDia;
		}
	    
	    
}
