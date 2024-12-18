package es.gossan.be.app.it.verifactu;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.aeat.suministroinformacion.CabeceraType;
import es.aeat.suministroinformacion.PersonaFisicaJuridicaESType;
import es.aeat.suministrolr.RegistroFacturaType;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.eaet.verifacu.ServiceVerifactu;
import es.gossan.it.eaet.verifacu.service.ServiceException;
import es.gossan.it.eaet.verifacu.service.ServiceResponseDTO;
import es.gossan.it.eaet.verifacu.service.ServiceResquestDTO;
import es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;

@Component("remitirComunicacionBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RemitirComunicacionBusiness implements IComunicarBusiness {

    @Autowired
    private IComunicacionesVFBusiness comunicacionesVFBusiness;
    @Autowired
    private IRegistrosVFBusiness registrosVFBusiness;
    @Autowired
    private ISettingsVFBusiness settingsVFBusiness;

    @Override
    @Nullable
    public Response doAction(ComunicacionVFDTO comunicacion, boolean test) throws BusinessException, RuleException, ApiException {
        try {
            if (comunicacion == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "comunicacion"));

            Response response = null;

            ServiceResquestDTO serviceResquest = generarServiceResquest(comunicacion);

            // Obtenemos la última configuración para la empresa.
            SettingVFDTO lastSetting = findLastSetting(comunicacion.getIdEmisorFactura());

            ServiceVerifactu serviceVerifactu = new ServiceVerifactu("PKCS12", lastSetting.getCertificadoRuta(), lastSetting.getCertificadoPass(),
                    test);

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
                comunicacion.setRequest(e.getLogEventOutSender().getPayload());
                comunicacion.setResponse(e.getLogEventInSender().getPayload());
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

        RegistroVFDTO registroFilter = new RegistroVFDTO();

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

        String nombreRazonEmisorFactura = "";// TODO Pendiente

        serviceResquest.setCabecera(generarCabecera(comunicacion.getIdEmisorFactura(), nombreRazonEmisorFactura));

        return serviceResquest;
    }

    private CabeceraType generarCabecera(String idEmisorFactura, String nombreRazonEmisor) {
        CabeceraType cabecera = new CabeceraType();

        cabecera.setObligadoEmision(new PersonaFisicaJuridicaESType());
        cabecera.getObligadoEmision().setNombreRazon(nombreRazonEmisor);
        cabecera.getObligadoEmision().setNIF(idEmisorFactura);

        return cabecera;
    }

    /**
     * Obtiene la ultima configuración en VeriFactu para el cif indicado.
     */
    private SettingVFDTO findLastSetting(String cif) throws BusinessException, RuleException, ApiException {
        if (StringUtils.isBlank(cif))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "cif"));

        SettingVFDTO filterSettingVF = new SettingVFDTO();

        if (StringUtils.startsWithIgnoreCase(cif, "ES"))
            filterSettingVF.setIdEmisorFactura(StringUtils.substring(cif, 2));
        else
            filterSettingVF.setIdEmisorFactura(cif);

        SettingVFDTO lastSettingVF = settingsVFBusiness.getLast(filterSettingVF);

        if (lastSettingVF == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format("No existe configuración para el IdEmisorFactura %s", filterSettingVF.getIdEmisorFactura()));

        return lastSettingVF;
    }

}
