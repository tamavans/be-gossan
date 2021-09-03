package es.gossan.be.clients.avatel.dto;

public class AvatelPaginacionClientesAbonadosDTO {
	
	
	private Integer numResultados;
	private Integer pagina;
	
	public AvatelPaginacionClientesAbonadosDTO() {
		super();
	}

	public AvatelPaginacionClientesAbonadosDTO(Integer numResultados, Integer pagina) {
		super();
		this.numResultados = numResultados;
		this.pagina = pagina;
	}



	public Integer getNumResultados() {
		return numResultados;
	}
	public void setNumResultados(Integer numResultados) {
		this.numResultados = numResultados;
	}
	public Integer getPagina() {
		return pagina;
	}
	public void setPagina(Integer pagina) {
		this.pagina = pagina;
	}
	
	
	
}
