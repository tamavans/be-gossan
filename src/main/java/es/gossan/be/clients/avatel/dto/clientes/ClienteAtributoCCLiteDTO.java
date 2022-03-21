package es.gossan.be.clients.avatel.dto.clientes;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.core.BasicDTO;

public class ClienteAtributoCCLiteDTO extends BasicDTO {

    /**
     * value
     */
    private static final long serialVersionUID = -7950756182918068472L;

    private AtributosDTO atributo;

    public ClienteAtributoCCLiteDTO() {
        super();
        atributo = new AtributosDTO();
    }

    public ClienteAtributoCCLiteDTO(AtributosDTO atributo) {
        super();
        this.atributo = atributo;
    }

    /**
     * @return the atributo
     */
    public AtributosDTO getAtributo() {
        return atributo;
    }

    /**
     * @param atributo
     *            the atributo to set
     */
    public void setAtributo(AtributosDTO atributo) {
        this.atributo = atributo;
    }

    public String getValue() {
        return super.getName();
    }

    public void setValue(String value) {
        super.setName(value);
    }

    @Deprecated
    @JsonIgnore
    public String getName() {
        return super.getName();
    }

    @Deprecated
    @JsonIgnore
    public void setName(String name) {
        super.setName(name);
    }

}
