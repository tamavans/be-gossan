package es.gossan.be.excel.dto;

import es.gossan.be.excel.estilos.TipoEstilo;

public class CeldaExcelDTO {

    private Object valor;

    private TipoEstilo estilo;

    public CeldaExcelDTO(Object valor, TipoEstilo tipo) {
        this.valor = valor;
        this.estilo = tipo;
    }

    public Object getValor() {
        return valor;
    }

    public void setValor(Object valor) {
        this.valor = valor;
    }

    public TipoEstilo getEstilo() {
        return estilo;
    }

    public void setEstilo(TipoEstilo estilo) {
        this.estilo = estilo;
    }

}
