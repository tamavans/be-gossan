package es.gossan.be.app.it.verifactu;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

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
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.respuestasuministro.RespuestaExpedidaType;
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

    private static final String PENDIENTE_DESARROLLO = "Pendiente desarrollo.";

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

    @Override
    public void doAction(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException {
        try {
            RespuestaRegFactuSistemaFacturacionTypeWrapper respuestaRegFactuSistemaFacturacionTypeWrapper = XMLUtils
                    .extractAndUnmarshalBody(comunicacion.getResponse(), RespuestaRegFactuSistemaFacturacionTypeWrapper.class);

            for (RespuestaExpedidaType respuestaExpedidaTypeLoop : respuestaRegFactuSistemaFacturacionTypeWrapper.getRespuestaLinea()) {
                RegistroVFDTO registro = actualizarRegistro(respuestaExpedidaTypeLoop);

                actualizarFactura(registro);

                generarExcepcionRegistroIncorrecto(registro, respuestaExpedidaTypeLoop);
            }

            comunicacion.setRespuestaProcesada(true);
            comunicacionesVFBusiness.modify(comunicacion);
        } catch (JAXBException | ParserConfigurationException | SAXException | IOException | TransformerException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private RegistroVFDTO actualizarRegistro(RespuestaExpedidaType respuestaExpedidaType) throws BusinessException, RuleException, ApiException {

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
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, respuestaExpedidaType.getEstadoRegistro()));
        }

        registro.setCodigoError(
                respuestaExpedidaType.getCodigoErrorRegistro() == null ? null : respuestaExpedidaType.getCodigoErrorRegistro().intValue());
        registro.setDescripcionError(respuestaExpedidaType.getDescripcionErrorRegistro());

        return registrosVFBusiness.modify(registro);
    }

    private void actualizarFactura(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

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
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, PENDIENTE_DESARROLLO);
                            default:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getTipo()));
                        }
                        break;
                    case REQUERIMIENTO:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.COMUNICADA);
                                break;
                            case ANULACION:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, PENDIENTE_DESARROLLO);
                            default:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getTipo()));
                        }
                        break;
                    default:
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getProceso()));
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
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, PENDIENTE_DESARROLLO);
                            default:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getTipo()));
                        }
                        break;
                    case REQUERIMIENTO:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.COMUNICADA_CON_INCIDENCIA);
                                break;
                            case ANULACION:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, PENDIENTE_DESARROLLO);
                            default:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getTipo()));
                        }
                        break;
                    default:
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getProceso()));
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
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, PENDIENTE_DESARROLLO);
                            default:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getTipo()));
                        }
                        break;
                    case REQUERIMIENTO:
                        switch (registro.getTipo()) {
                            case ALTA:
                                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.RECHAZADA);
                                break;
                            case ANULACION:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, PENDIENTE_DESARROLLO);
                            default:
                                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getTipo()));
                        }
                        break;
                    default:
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getProceso()));
                }
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registro.getEstado()));
        }

        facturaBIBusiness.modify(factura);
    }

    /**
     * Genera una excepción de tipo <code>ExcepcionVFTipoEnum.REGISTRO_INCORRECTO</code> si el registro no es correcto.
     */
    private void generarExcepcionRegistroIncorrecto(RegistroVFDTO registro, RespuestaExpedidaType respuestaExpedidaType)
            throws BusinessException, RuleException, ApiException {
        if (registro.getEstado() != RegistroVFEstadoEnum.CORRECTO) {
            ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

            excepcion.setTipo(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO);
            excepcion.setDescripcion(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO.getDescripcion());
            excepcion.setDetalle(String.format("VeriFactu-%s: %s", respuestaExpedidaType.getCodigoErrorRegistro(),
                    respuestaExpedidaType.getDescripcionErrorRegistro()));
            excepcion.setRegistro(registro);
            excepcion.setEmpresa(registro.getEmpresa());
            excepcion.setNotificarSoporte(true);

            excepcionesVFBusiness.persistir(excepcion);
        }
    }

}
