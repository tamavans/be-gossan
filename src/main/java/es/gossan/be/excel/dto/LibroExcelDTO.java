package es.gossan.be.excel.dto;

import java.util.List;

public class LibroExcelDTO {

    private List<HojaExcelDTO> listaHojas;

    public List<HojaExcelDTO> getListaHojas() {
        return listaHojas;
    }

    public void setListaHojas(List<HojaExcelDTO> listaHojas) {
        this.listaHojas = listaHojas;
    }
}
