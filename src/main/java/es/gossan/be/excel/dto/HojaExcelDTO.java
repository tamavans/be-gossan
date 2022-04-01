package es.gossan.be.excel.dto;

import java.util.ArrayList;
import java.util.List;

public class HojaExcelDTO {

    private String nombre;
    private List<FilaExcelDTO> filas;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<FilaExcelDTO> getFilas() {
        return filas;
    }

    public void setFilas(List<FilaExcelDTO> filas) {
        this.filas = filas;
    }

    public void addFila(FilaExcelDTO fila) {
        if (filas == null) {
            filas = new ArrayList<>();
        }
        filas.add(fila);
    }
}
