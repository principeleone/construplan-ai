package model;

public class Meta {

	private int idMeta;
	private Tarea tarea;
	private double cantidad;
	private double horasEquivalentes;
	private boolean libre;

	public int getIdMeta() {
		return idMeta;
	}

	public void setIdMeta(int idMeta) {
		this.idMeta = idMeta;
	}

	public Tarea getTarea() {
		return tarea;
	}

	public void setTarea(Tarea tarea) {
		this.tarea = tarea;
	}

	public double getCantidad() {
		return cantidad;
	}

	public void setCantidad(double cantidad) {
		this.cantidad = cantidad;
	}

	public double getHorasEquivalentes() {
		return horasEquivalentes;
	}

	public void setHorasEquivalentes(double horasEquivalentes) {
		this.horasEquivalentes = horasEquivalentes;
	}

	public boolean isLibre() {
		return libre;
	}

	public void setLibre(boolean principal) {
		this.libre = principal;
	}

}
