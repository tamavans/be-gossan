package es.gossan.be.app.it.verifactu;

import java.io.IOException;
import java.util.Objects;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.helpers.validations.ValidationUtils;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.respuestasuministro.EstadoRegistroType;
import es.gossan.it.aeat.verifactu.respuestasuministro.RespuestaExpedidaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.EstadoRegistroSFType;
import es.gossan.it.aeat.verifactu.wrapper.RespuestaRegFactuSistemaFacturacionTypeWrapper;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProcesarRespuestaComunicacionBusiness implements IProcesarRespuestaBusiness {

    private static final String KEY_VALUE = "%s=%s";

    private static final String REGISTRO = "registro";

    private static final int REGISTRO_DE_FACTURACION_DUPLICADO = 3000;

    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IFacturaBIBusiness facturaBIBusiness;
    private final IExcepcionesVFBusiness excepcionesVFBusiness;
    private final IComunicacionesVFBusiness comunicacionesVFBusiness;

    @Autowired
    public ProcesarRespuestaComunicacionBusiness(//
            IRegistrosVFBusiness registrosVFBusiness, //
            IFacturaBIBusiness facturaBIBusiness, //
            IExcepcionesVFBusiness excepcionesVFBusiness, //
            IComunicacionesVFBusiness comunicacionesVFBusiness//
    ) {
        this.registrosVFBusiness = registrosVFBusiness;
        this.facturaBIBusiness = facturaBIBusiness;
        this.excepcionesVFBusiness = excepcionesVFBusiness;
        this.comunicacionesVFBusiness = comunicacionesVFBusiness;
    }

    /**
     * Procesa la respuesta de AET de una comunicación.
     */
    @Override
    public void doAction(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException {
        try {
            Objects.requireNonNull(comunicacion, "comunicacion");
            Objects.requireNonNull(comunicacion.getResponse(), "comunicacion.response");

            RespuestaRegFactuSistemaFacturacionTypeWrapper respuestaRegFactuSistemaFacturacionTypeWrapper = XMLUtils
                    .extractAndUnmarshalBody(comunicacion.getResponse(), RespuestaRegFactuSistemaFacturacionTypeWrapper.class);

            for (RespuestaExpedidaType respuestaExpedidaTypeLoop : respuestaRegFactuSistemaFacturacionTypeWrapper.getRespuestaLinea()) {
                RegistroVFDTO registro = actualizarRegistro(respuestaExpedidaTypeLoop);

                RegistroVFDTO registroDuplicado = registroDuplicado(respuestaExpedidaTypeLoop, registro);

                if (registroDuplicado != null)
                    registro = registroDuplicado;

                actualizarFactura(registro);

                generarExcepcionRegistroIncorrecto(registro);
            }

            comunicacion.setRespuestaProcesada(true);
            comunicacionesVFBusiness.modify(comunicacion);
        } catch (JAXBException | ParserConfigurationException | SAXException | IOException | TransformerException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Actualiza el estado, código de error y descripción de error de un registro.
     * 
     * @return Registro actualizado.
     */
    private RegistroVFDTO actualizarRegistro(RespuestaExpedidaType respuestaExpedidaType) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(respuestaExpedidaType, "respuestaExpedidaType");
        Objects.requireNonNull(respuestaExpedidaType.getRefExterna(), "respuestaExpedidaType.refExterna");
        Objects.requireNonNull(respuestaExpedidaType.getEstadoRegistro(), "respuestaExpedidaType.estadoRegistro");
        ValidationUtils.requireNumeric(respuestaExpedidaType.getRefExterna(), "respuestaExpedidaType.refExterna={}");

        RegistroVFDTO registro = registrosVFBusiness
                .findById(RegistroVFDTO.builder().id(Long.parseLong(respuestaExpedidaType.getRefExterna())).build());

        switch (respuestaExpedidaType.getEstadoRegistro()) {
            case CORRECTO:
                registro.setEstado(RegistroVFEstadoEnum.CORRECTO);
                break;
            case ACEPTADO_CON_ERRORES:
                registro.setEstado(RegistroVFEstadoEnum.ACEPTADO_CON_ERRORES);
                break;
            case INCORRECTO:
                registro.setEstado(RegistroVFEstadoEnum.INCORRECTO);
                break;
            default:
                throw new IllegalArgumentException(String.format(KEY_VALUE, EstadoRegistroType.class, respuestaExpedidaType.getEstadoRegistro()));
        }

        registro.setCodigoError(
                respuestaExpedidaType.getCodigoErrorRegistro() == null ? null : respuestaExpedidaType.getCodigoErrorRegistro().intValue());
        registro.setDescripcionError(respuestaExpedidaType.getDescripcionErrorRegistro());

        return registrosVFBusiness.modify(registro);
    }

    /**
     * Actualizar el estado de una factura en VeriFactu.
     */
    private void actualizarFactura(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(registro, REGISTRO);
        Objects.requireNonNull(registro.getEstado(), "registro.estado");
        Objects.requireNonNull(registro.getProceso(), "registro.proceso");
        Objects.requireNonNull(registro.getTipo(), "registro.tipo");

        FacturaBIDTO factura = facturaBIBusiness.findById(new FacturaBIDTO(registro.getFactura().getId()));

        switch (registro.getEstado()) {
            case CORRECTO:
                switch (registro.getProceso()) {
                    case REMISION:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.COMUNICADA);
                                break;
                            case ANULACION:
                                throw new NotImplementedException();
                            default:
                                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registro.getTipo()));
                        }
                        break;
                    case REQUERIMIENTO:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.COMUNICADA);
                                break;
                            case ANULACION:
                                throw new NotImplementedException();
                            default:
                                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registro.getTipo()));
                        }
                        break;
                    default:
                        throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, registro.getProceso()));
                }
                break;
            case ACEPTADO_CON_ERRORES:
                switch (registro.getProceso()) {
                    case REMISION:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.COMUNICADA_CON_INCIDENCIA);
                                break;
                            case ANULACION:
                                throw new NotImplementedException();
                            default:
                                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registro.getTipo()));
                        }
                        break;
                    case REQUERIMIENTO:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.COMUNICADA_CON_INCIDENCIA);
                                break;
                            case ANULACION:
                                throw new NotImplementedException();
                            default:
                                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registro.getTipo()));
                        }
                        break;
                    default:
                        throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, registro.getProceso()));
                }
                break;
            case INCORRECTO:
                switch (registro.getProceso()) {
                    case REMISION:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.RECHAZADA);
                                break;
                            case ANULACION:
                                throw new NotImplementedException();
                            default:
                                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registro.getTipo()));
                        }
                        break;
                    case REQUERIMIENTO:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.RECHAZADA);
                                break;
                            case ANULACION:
                                throw new NotImplementedException();
                            default:
                                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registro.getTipo()));
                        }
                        break;
                    default:
                        throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, registro.getProceso()));
                }
                break;
            default:
                throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFEstadoEnum.class, registro.getEstado()));
        }

        facturaBIBusiness.modify(factura);
    }

    /**
     * Crea una excepción de tipo {@link ExcepcionVFTipoEnum#REGISTRO_INCORRECTO} si el estado del registro es diferente
     * {@link RegistroVFEstadoEnum#CORRECTO}.
     */
    private void generarExcepcionRegistroIncorrecto(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(registro, REGISTRO);
        Objects.requireNonNull(registro.getEstado(), "registro.estado");
        Objects.requireNonNull(registro.getEmpresa(), "registro.empresa");

        if (registro.getEstado() != RegistroVFEstadoEnum.CORRECTO) {

            Objects.requireNonNull(registro.getCodigoError(), "registro.codigoError");
            ValidationUtils.requireNonBlank(registro.getDescripcionError(), "registro.codigoError");

            ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

            excepcion.setTipo(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO);
            excepcion.setDescripcion(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO.getDescripcion());
            excepcion.setDetalle(String.format("VeriFactu-%s: %s", registro.getCodigoError(), registro.getDescripcionError()));
            excepcion.setRegistro(registro);
            excepcion.setEmpresa(registro.getEmpresa());
            excepcion.setNotificarSoporte(true);

            excepcionesVFBusiness.persistir(excepcion);
        }
    }

    /**
     * Esta situación no se debería de dar, pero en caso de problemas con alguna comunicación podemos reenviar la comunicación y la AET nos indicará
     * si el registro está duplicado.
     * 
     * La AET no informa de la refExterna ya existente en la AET, solo ofrece es estado, el codigoError y descripciónError.
     * 
     * @param respuestaExpedidaType
     *            Respuesta de la AET.
     * @param registro
     *            Registro duplicado.
     * 
     * @return Nuevo registro a partir de los datos de <code>registro</code> con la información común, y con el estado, código de error y descripción
     *         del error existente en la AET.<br>
     *         <code>null</code> si no existe registro duplicado.
     */
    private RegistroVFDTO registroDuplicado(RespuestaExpedidaType respuestaExpedidaType, RegistroVFDTO registro) {
        Objects.requireNonNull(registro, REGISTRO);
        Objects.requireNonNull(respuestaExpedidaType, "respuestaExpedidaType");

        RegistroVFDTO registroDuplicado = null;

        if (registro.getCodigoError() != null && registro.getCodigoError() == REGISTRO_DE_FACTURACION_DUPLICADO) {

            Objects.requireNonNull(registro.getEmpresa(), "registro.empresa");
            Objects.requireNonNull(registro.getTipo(), "registro.tipo");
            Objects.requireNonNull(registro.getFactura(), "registro.factura");
            Objects.requireNonNull(registro.getXml(), "registro.xml");
            Objects.requireNonNull(registro.getProceso(), "registro.proceso");
            Objects.requireNonNull(respuestaExpedidaType.getRegistroDuplicado(), "respuestaExpedidaType.registroDuplicado");
            Objects.requireNonNull(respuestaExpedidaType.getRegistroDuplicado().getEstadoRegistroDuplicado(),
                    "respuestaExpedidaType.registroDuplicado.estadoRegistroDuplicado");

            registroDuplicado = new RegistroVFDTO();

            registroDuplicado.setEmpresa(registro.getEmpresa());
            registroDuplicado.setTipo(registro.getTipo());
            registroDuplicado.setFactura(registro.getFactura());
            registroDuplicado.setXml(registro.getXml());
            registroDuplicado.setProceso(registro.getProceso());

            switch (respuestaExpedidaType.getRegistroDuplicado().getEstadoRegistroDuplicado()) {
                case CORRECTA:
                    registroDuplicado.setEstado(RegistroVFEstadoEnum.CORRECTO);
                    break;
                case ACEPTADA_CON_ERRORES:
                    registroDuplicado.setEstado(RegistroVFEstadoEnum.ACEPTADO_CON_ERRORES);
                    break;
                default:
                    throw new IllegalArgumentException(String.format(KEY_VALUE, EstadoRegistroSFType.class,
                            respuestaExpedidaType.getRegistroDuplicado().getEstadoRegistroDuplicado()));
            }

            registroDuplicado.setCodigoError(respuestaExpedidaType.getRegistroDuplicado().getCodigoErrorRegistro() == null ? null
                    : respuestaExpedidaType.getRegistroDuplicado().getCodigoErrorRegistro().intValue());
            registroDuplicado.setDescripcionError(respuestaExpedidaType.getRegistroDuplicado().getDescripcionErrorRegistro());
        }

        return registroDuplicado;
    }
}
