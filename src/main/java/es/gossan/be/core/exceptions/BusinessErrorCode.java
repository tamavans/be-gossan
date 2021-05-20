package es.gossan.be.core.exceptions;

/**
 * Contine los codigos de error, estos errores estarán recogidos en un propeties.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum BusinessErrorCode {
    /** ERROR INTERNO **/
    ERROR_INTERNO("COD_0000001"),
    /** ARGUMENTOS INCORRECTOS **/
    ILLEGAL_ARGUMENT("COD_0000002"),
    /** ARGUMENTOS INCORRECTOS **/
    ILLEGAL_EXPRESSION("COD_0000003"),
    /** ERROR EN LA COMuNICACION CON FELIX **/
    ERROR_ALEA_FELIX("COD_0000004"),
    /** ERROR COMUNICACION CLEARPASS **/
    ERROR_CLEARPASS("COD_0000005"),
    /** ERROR COMUNICACION SAGE **/
    ERROR_SAGE("COD_0000006");

    /**
     * codigo de error.
     */
    private String code;

    /**
     * BusinessErrorCode.
     * 
     * @param code
     *            codigo
     */
    private BusinessErrorCode(String code) {
        this.code = code;
    }

    /**
     * devuelve el codigo de error.
     * 
     * @return
     */
    public String getCode() {
        return code;
    }
}
