package es.gossan.be.clients.emagina.dto;

public class RecepcionConfirmacionContrato {

    private Long idDocumento;
    private String clausula_comercial;
    private String clausula_perfil;
    private String clausula_grup;
    private String estado;
    private String certificado;
    private String id_operacion;

    public RecepcionConfirmacionContrato() {
    }

    public RecepcionConfirmacionContrato(Long idDocumento, String clausula_comercial, String clausula_perfil, String clausula_grup, String estado,
            String certificado, String id_operacion) {
        super();
        this.idDocumento = idDocumento;
        this.clausula_comercial = clausula_comercial;
        this.clausula_perfil = clausula_perfil;
        this.clausula_grup = clausula_grup;
        this.estado = estado;
        this.certificado = certificado;
        this.id_operacion = id_operacion;
    }

    public RecepcionConfirmacionContrato(String clausula_comercial, String clausula_perfil, String clausula_grup, String estado, String certificado,
            String id_operacion) {
        this(null, clausula_comercial, clausula_perfil, clausula_grup, estado, certificado, id_operacion);
    }

    public Long getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(Long idDocumento) {
        this.idDocumento = idDocumento;
    }

    public String getClausula_comercial() {
        return clausula_comercial;
    }

    public void setClausula_comercial(String clausula_comercial) {
        this.clausula_comercial = clausula_comercial;
    }

    public String getClausula_perfil() {
        return clausula_perfil;
    }

    public void setClausula_perfil(String clausula_perfil) {
        this.clausula_perfil = clausula_perfil;
    }

    public String getClausula_grup() {
        return clausula_grup;
    }

    public void setClausula_grup(String clausula_grup) {
        this.clausula_grup = clausula_grup;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCertificado() {
        return certificado;
    }

    public void setCertificado(String certificado) {
        this.certificado = certificado;
    }

    public String getId_operacion() {
        return id_operacion;
    }

    public void setId_operacion(String id_operacion) {
        this.id_operacion = id_operacion;
    }

}
