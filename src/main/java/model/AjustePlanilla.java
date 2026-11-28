package model;

public class AjustePlanilla {

	 private int idAjuste;
	    private Planilla planilla;
	    private TipoAjuste tipo; // ADELANTO, DESCUENTO
	    private double monto;
	    private String motivo;
		public int getIdAjuste() {
			return idAjuste;
		}
		public void setIdAjuste(int idAjuste) {
			this.idAjuste = idAjuste;
		}
		public Planilla getPlanilla() {
			return planilla;
		}
		public void setPlanilla(Planilla planilla) {
			this.planilla = planilla;
		}
		public TipoAjuste getTipo() {
			return tipo;
		}
		public void setTipo(TipoAjuste tipo) {
			this.tipo = tipo;
		}
		public double getMonto() {
			return monto;
		}
		public void setMonto(double monto) {
			this.monto = monto;
		}
		public String getMotivo() {
			return motivo;
		}
		public void setMotivo(String motivo) {
			this.motivo = motivo;
		}
	    
	    
}
