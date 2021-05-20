package es.gossan.be.clients.emagina.dto;

import java.io.Serializable;

public class ConfirmacionContratoDTO implements Serializable {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -8370900647665058447L;

    private Integer code;
    private String status;
    private String id_contract;

    public ConfirmacionContratoDTO() {
    }

    public ConfirmacionContratoDTO(Integer code, String status, String id_contract) {
        this.code = code;
        this.status = status;
        this.id_contract = id_contract;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getId_contract() {
        return id_contract;
    }

    public void setId_contract(String id_contract) {
        this.id_contract = id_contract;
    }

}
