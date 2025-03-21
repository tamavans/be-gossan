package es.gossan.be.app.it.verifactu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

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
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProcesarRespuestaComunicacionBusiness implements IProcesarRespuestaBusiness {

    private static final Logger logger = LoggerFactory.getLogger(ProcesarRespuestaComunicacionBusiness.class);

    private static final String PENDIENTE_DESARROLLO = "Pendiente desarrollo.";

    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IFacturaBIBusiness facturaBIBusiness;
    private final IExcepcionesVFBusiness excepcionesVFBusiness;

    @Autowired
    public ProcesarRespuestaComunicacionBusiness(//
            IRegistrosVFBusiness registrosVFBusiness, //
            IFacturaBIBusiness facturaBIBusiness, //
            IExcepcionesVFBusiness excepcionesVFBusiness //
    ) {
        this.registrosVFBusiness = registrosVFBusiness;
        this.facturaBIBusiness = facturaBIBusiness;
        this.excepcionesVFBusiness = excepcionesVFBusiness;
    }

    @Override
    public void doAction(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException {
        try {
            RespuestaRegFactuSistemaFacturacionTypeWrapper respuestaRegFactuSistemaFacturacionTypeWrapper = XMLUtils
                    .convertStringToObject(comunicacion.getResponse(), RespuestaRegFactuSistemaFacturacionTypeWrapper.class);

            for (RespuestaExpedidaType respuestaExpedidaTypeLoop : respuestaRegFactuSistemaFacturacionTypeWrapper.getRespuestaLinea()) {
                RegistroVFDTO registro = actualizarRegistro(respuestaExpedidaTypeLoop);

                actualizarFactura(registro);

                generarExcepcionVFAnomaliaComunicacion(registro);
            }
        } catch (Exception e) {
            tratarException(e);
        }
    }

    private RegistroVFDTO actualizarRegistro(RespuestaExpedidaType respuestaExpedidaType) throws BusinessException, RuleException, ApiException {

        RegistroVFDTO registro = registrosVFBusiness.findById(new RegistroVFDTO(Long.parseLong(respuestaExpedidaType.getRefExterna())));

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
     * Genera una excepcion por anomalia de comunicación si el registro no tiene de estado CORRECTO.
     */
    private void generarExcepcionVFAnomaliaComunicacion(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        if (registro.getEstado() != RegistroVFEstadoEnum.CORRECTO) {
            ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

            excepcion.setTipo(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO);
            excepcion.setDescripcion(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO.getDescripcion());
            excepcion.setRegistro(registro);

            excepcionesVFBusiness.create(excepcion);
        }
    }

    private void tratarException(Exception e) {
        try {
            ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

            excepcion.setTipo(ExcepcionVFTipoEnum.DESCONOCIDA);
            excepcion.setDescripcion(e.getMessage());
            excepcion.setDetalle(e.toString());

            excepcionesVFBusiness.create(excepcion);
        } catch (Exception e1) {
            logger.error(e.getMessage(), e);
            logger.error(e1.getMessage(), e1);
        }
    }

}
