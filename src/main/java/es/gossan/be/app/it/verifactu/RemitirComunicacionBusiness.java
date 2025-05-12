package es.gossan.be.app.it.verifactu;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.ServiceVerifactu;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.it.aeat.verifactu.service.ServiceResponseDTO;
import es.gossan.it.aeat.verifactu.service.ServiceResquestDTO;
import es.gossan.it.aeat.verifactu.suministroinformacion.CabeceraType;
import es.gossan.it.aeat.verifactu.suministroinformacion.PersonaFisicaJuridicaESType;
import es.gossan.it.aeat.verifactu.suministrolr.RegistroFacturaType;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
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
public class RemitirComunicacionBusiness implements IComunicarBusiness {

    private final IComunicacionesVFBusiness comunicacionesVFBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;

    @Autowired
    public RemitirComunicacionBusiness(//
            IComunicacionesVFBusiness comunicacionesVFBusiness, //
            IRegistrosVFBusiness registrosVFBusiness //
    ) {
        this.comunicacionesVFBusiness = comunicacionesVFBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
    }

    @Override
    @Nullable
    public Response doAction(ComunicacionVFDTO comunicacion, boolean test) throws BusinessException, RuleException, ApiException {
        try {
            if (comunicacion == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "comunicacion"));

            if (comunicacion.getEmpresa() == null || comunicacion.getEmpresa().getId() == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "comunicacion.empresa.id"));

            if (StringUtils.isBlank(comunicacion.getEmpresa().getCertificadoRuta()))
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "comunicacion.empresa.certificadoRuta"));

            if (StringUtils.isBlank(comunicacion.getEmpresa().getCertificadoPass()))
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "comunicacion.empresa.certificadoPass"));

            Response response = null;

            ServiceResquestDTO serviceResquest = generarServiceResquest(comunicacion);

            ServiceVerifactu serviceVerifactu = new ServiceVerifactu("PKCS12", comunicacion.getEmpresa().getCertificadoRuta(),
                    comunicacion.getEmpresa().getCertificadoPass(), test);

            response = new Response();

            try {
                ServiceResponseDTO serviceResponse;

                switch (comunicacion.getProceso()) {
                    case REMISION:
                        serviceResponse = serviceVerifactu.remision(serviceResquest);
                        break;
                    case REQUERIMIENTO:
                        serviceResponse = serviceVerifactu.requerimiento(serviceResquest);
                        break;
                    default:
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, comunicacion.getProceso()));
                }

                comunicacion.setAddress(serviceResponse.getLogEventInSender().getAddress());
                comunicacion.setCsv(serviceResponse.getCsv());
                comunicacion.setEstado(ComunicacionVFEstadoEnum.fromValue(serviceResponse.getEstadoEnvio().value()));
                comunicacion.setRequest(serviceResponse.getLogEventOutSender().getPayload());
                comunicacion.setResponse(serviceResponse.getLogEventInSender().getPayload());

                response.setRespuestaLinea(serviceResponse.getRespuestaLinea());
                response.setTiempoEsperaEnvio(serviceResponse.getTiempoEsperaEnvio());
            } catch (ServiceException e) {
                comunicacion.setRequest(e.getLogEventOutSender() != null ? e.getLogEventOutSender().getPayload() : null);
                comunicacion.setResponse(e.getLogEventInSender() != null ? e.getLogEventInSender().getPayload() : null);
                comunicacion.setException(e.toString());
            } catch (Exception e) {
                comunicacion.setException(e.toString());
            }

            comunicacionesVFBusiness.modify(comunicacion);

            response.setComunicacion(comunicacion);

            return response;
        } catch (JAXBException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private ServiceResquestDTO generarServiceResquest(ComunicacionVFDTO comunicacion)
            throws BusinessException, RuleException, ApiException, JAXBException {

        RegistroVFCriteriaDTO registroFilter = new RegistroVFCriteriaDTO();

        registroFilter.setComunicacion(comunicacion);

        List<RegistroVFDTO> listRegistroComunicacion = registrosVFBusiness.find(registroFilter);

        ServiceResquestDTO serviceResquest = null;

        if (listRegistroComunicacion.isEmpty())
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format("No existen registros asociados a la comunicacón %s", comunicacion.getId()));

        serviceResquest = new ServiceResquestDTO();

        serviceResquest.setListRegistroFactura(new ArrayList<>());

        for (RegistroVFDTO registroLoop : listRegistroComunicacion) {
            RegistroFacturaType registroFacturaType = new RegistroFacturaType();

            switch (registroLoop.getTipo()) {
                case ALTA:
                    registroFacturaType
                            .setRegistroAlta(XMLUtils.convertStringToObject(registroLoop.getXml(), RegistroFacturacionAltaTypeWrapper.class));
                    break;
                case ANULACION:
                    registroFacturaType.setRegistroAnulacion(
                            XMLUtils.convertStringToObject(registroLoop.getXml(), RegistroFacturacionAnulacionTypeWrapper.class));
                    break;
                default:
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                            String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registroLoop.getTipo()));
            }

            serviceResquest.getListRegistroFactura().add(registroFacturaType);
        }

        serviceResquest.setCabecera(generarCabecera(comunicacion.getEmpresa()));

        return serviceResquest;
    }

    private CabeceraType generarCabecera(EmpresaBIDTO empresa) {
        CabeceraType cabecera = new CabeceraType();

        cabecera.setObligadoEmision(new PersonaFisicaJuridicaESType());
        cabecera.getObligadoEmision().setNombreRazon(empresa.getName());
        cabecera.getObligadoEmision().setNIF(getIdEmisorFacturaFromEmpresa(empresa));

        return cabecera;
    }

    /**
     * Obtiene el ID del emisor de una factura a partir del CIF de una empresa.
     *
     * Esta función asume que el CIF de una empresa española comienza con "ES". Si es así, se elimina el prefijo "ES" y se devuelve el resto del CIF
     * como ID del emisor. En caso contrario, se devuelve el CIF completo.
     *
     * @param empresa
     *            Empresa de la que se quiere obtener el IdEmisorFactura
     * @return El ID del emisor de la factura.
     */
    private String getIdEmisorFacturaFromEmpresa(EmpresaBIDTO empresa) {
        if (StringUtils.startsWithIgnoreCase(empresa.getCif(), "ES"))
            return StringUtils.substring(empresa.getCif(), 2);
        else
            return empresa.getCif();
    }
}
