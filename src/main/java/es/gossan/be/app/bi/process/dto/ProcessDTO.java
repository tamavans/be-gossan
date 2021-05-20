package es.gossan.be.app.bi.process.dto;

import java.util.List;

public class ProcessDTO {

    private List<String> datos;
    private List<STRegCargos> cargos;

    public ProcessDTO() {
    }

    /**
     * @return the datos
     */
    public List<String> getDatos() {
        return datos;
    }

    /**
     * @param datos
     *            the datos to set
     */
    public void setDatos(List<String> datos) {
        this.datos = datos;
    }

    /**
     * @return the cargos
     */
    public List<STRegCargos> getCargos() {
        return cargos;
    }

    /**
     * @param cargos
     *            the cargos to set
     */
    public void setCargos(List<STRegCargos> cargos) {
        this.cargos = cargos;
    }

}
