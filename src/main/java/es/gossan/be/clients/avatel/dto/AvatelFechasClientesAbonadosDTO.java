package es.gossan.be.clients.avatel.dto;

import java.util.Date;

public class AvatelFechasClientesAbonadosDTO {

	private Date desde;
	private Date hasta;
	
	public AvatelFechasClientesAbonadosDTO() {
		super();
	}
	
	public Date getDesde() {
		return desde;
	}
	public void setDesde(Date desde) {
		this.desde = desde;
	}
	public Date getHasta() {
		return hasta;
	}
	public void setHasta(Date hasta) {
		this.hasta = hasta;
	}
	
}
