package es.gossan.be.excel.dto;

import java.util.ArrayList;
import java.util.List;

public class FilaExcelDTO {

    private List<CeldaExcelDTO> celdas;

    public List<CeldaExcelDTO> getCeldas() {
        return celdas;
    }

    public void setCeldas(List<CeldaExcelDTO> celdas) {
        this.celdas = celdas;
    }

    public void addCelda(CeldaExcelDTO celda) {
        if (celdas == null) {
            celdas = new ArrayList<>();
        }
        celdas.add(celda);
    }

}
