package es.gossan.be.clients.avatel.dto.clientes;

import java.util.Date;
import java.util.List;

import es.gossan.be.clients.avatel.dto.abonados.AbonadosCCLiteDTO;
import es.gossan.common.dto.core.BasicDTO;

public class ClienteCCLiteDTO extends BasicDTO {
    /**
     * id zone comercial
     * 
     */
    private static final long serialVersionUID = -3079968603242750011L;

    private Date fecAlta;
    private String txtNombre;
    private String txtApellido;
    private String txtLastApellido;
    private String txtIndfiscal;
    private String txtEmail;
    private List<ClienteAtributoCCLiteDTO> atributos;
    private List<AbonadosCCLiteDTO> abonados;

    /**
     * @return the fecAlta
     */
    public Date getFecAlta() {
        return fecAlta;
    }

    /**
     * @param fecAlta
     *            the fecAlta to set
     */
    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    /**
     * @return the txtNombre
     */
    public String getTxtNombre() {
        return txtNombre;
    }

    /**
     * @param txtNombre
     *            the txtNombre to set
     */
    public void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    /**
     * @return the txtApellido
     */
    public String getTxtApellido() {
        return txtApellido;
    }

    /**
     * @param txtApellido
     *            the txtApellido to set
     */
    public void setTxtApellido(String txtApellido) {
        this.txtApellido = txtApellido;
    }

    /**
     * @return the txtLastApellido
     */
    public String getTxtLastApellido() {
        return txtLastApellido;
    }

    /**
     * @param txtLastApellido
     *            the txtLastApellido to set
     */
    public void setTxtLastApellido(String txtLastApellido) {
        this.txtLastApellido = txtLastApellido;
    }

    /**
     * @return the txtIndfiscal
     */
    public String getTxtIndfiscal() {
        return txtIndfiscal;
    }

    /**
     * @param txtIndfiscal
     *            the txtIndfiscal to set
     */
    public void setTxtIndfiscal(String txtIndfiscal) {
        this.txtIndfiscal = txtIndfiscal;
    }

    /**
     * @return the txtEmail
     */
    public String getTxtEmail() {
        return txtEmail;
    }

    /**
     * @param txtEmail
     *            the txtEmail to set
     */
    public void setTxtEmail(String txtEmail) {
        this.txtEmail = txtEmail;
    }

    /**
     * @return the atributos
     */
    public List<ClienteAtributoCCLiteDTO> getAtributos() {
        return atributos;
    }

    /**
     * @param atributos
     *            the atributos to set
     */
    public void setAtributos(List<ClienteAtributoCCLiteDTO> atributos) {
        this.atributos = atributos;
    }

    /**
     * @return the abonados
     */
    public List<AbonadosCCLiteDTO> getAbonados() {
        return abonados;
    }

    /**
     * @param abonados
     *            the abonados to set
     */
    public void setAbonados(List<AbonadosCCLiteDTO> abonados) {
        this.abonados = abonados;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return super.getId();
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        super.setId(codCliente);

    }
}
