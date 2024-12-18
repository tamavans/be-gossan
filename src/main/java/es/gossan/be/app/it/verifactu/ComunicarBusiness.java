// package es.gossan.be.app.it.verifactu;
//
// import java.util.ArrayList;
// import java.util.Date;
// import java.util.List;
//
// import javax.annotation.Nullable;
//
// import org.apache.commons.lang3.StringUtils;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Propagation;
// import org.springframework.transaction.annotation.Transactional;
// import org.springframework.web.context.annotation.RequestScope;
//
// import es.aeat.suministroinformacion.CabeceraType;
// import es.aeat.suministroinformacion.PersonaFisicaJuridicaESType;
// import es.aeat.suministrolr.RegistroFacturaType;
// import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
// import es.gossan.common.dto.app.it.verifactu.ComunicacionVFEstadoEnum;
// import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
// import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
// import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
// import es.gossan.common.utils.Constantes;
// import es.gossan.helpers.xml.XMLUtils;
// import es.gossan.it.eaet.verifacu.ServiceVerifactu;
// import es.gossan.it.eaet.verifacu.service.ServiceException;
// import es.gossan.it.eaet.verifacu.service.ServiceResponseDTO;
// import es.gossan.it.eaet.verifacu.service.ServiceResquestDTO;
// import es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAltaTypeWrapper;
// import es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
// import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
// import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
// import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
// import es.gossan.kernel.core.exceptions.ApiException;
// import es.gossan.kernel.core.exceptions.BusinessErrorCode;
// import es.gossan.kernel.core.exceptions.BusinessException;
// import es.gossan.kernel.core.exceptions.BusinessInternalException;
// import es.gossan.kernel.core.exceptions.RuleException;
// import jakarta.xml.bind.JAXBException;
//
// @Component("comunicarBusiness")
// @RequestScope
// @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
// public class ComunicarBusiness implements IComunicarBusiness {
//
// @Autowired
// private IComunicacionesVFBusiness comunicacionesVFBusiness;
// @Autowired
// private IRegistrosVFBusiness registrosVFBusiness;
// @Autowired
// private ISettingsVFBusiness settingsVFBusiness;
//
// @Override
// @Nullable
// public Response doAction(String idEmisorFactura, String nombreRazonEmisorFactura, VerifactuProcesoEnum proceso, boolean test)
// throws BusinessException, RuleException, ApiException {
// try {
// if (StringUtils.isBlank(idEmisorFactura))
// throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
// String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "idEmisorFactura"));
//
// if (proceso == VerifactuProcesoEnum.REGISTRO)
// throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
// String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "proceso", proceso.name()));
//
// Response response = null;
//
// ServiceResquestDTO serviceResquest = generarServiceResquest(idEmisorFactura, nombreRazonEmisorFactura, proceso);
//
// if (serviceResquest != null) {
// ComunicacionVFDTO comunicacion = new ComunicacionVFDTO();
// comunicacion.setFecha(new Date());
// comunicacion.setIdEmisorFactura(idEmisorFactura);
// comunicacion.setProceso(proceso);
//
// // Obtenemos la última configuración para la empresa.
// SettingVFDTO lastSettingVF = findLastSettingVF(idEmisorFactura);
//
// ServiceVerifactu serviceVerifactu = new ServiceVerifactu("PKCS12", lastSettingVF.getCertificadoRuta(),
// lastSettingVF.getCertificadoPass(), test);
//
// response = new Response();
//
// try {
// ServiceResponseDTO serviceResponse;
//
// switch (proceso) {
// case REMISION:
// serviceResponse = serviceVerifactu.remision(serviceResquest);
// break;
// case REQUERIMIENTO:
// serviceResponse = serviceVerifactu.requerimiento(serviceResquest);
// break;
// default:
// throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
// String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, proceso));
// }
//
// comunicacion.setAddress(serviceResponse.getLogEventInSender().getAddress());
// comunicacion.setCsv(serviceResponse.getCsv());
// comunicacion.setEstado(ComunicacionVFEstadoEnum.fromValue(serviceResponse.getEstadoEnvio().value()));
// comunicacion.setRequest(serviceResponse.getLogEventOutSender().getPayload());
// comunicacion.setResponse(serviceResponse.getLogEventInSender().getPayload());
//
// response.setRespuestaLinea(serviceResponse.getRespuestaLinea());
// response.setTiempoEsperaEnvio(serviceResponse.getTiempoEsperaEnvio());
// } catch (ServiceException e) {
// comunicacion.setRequest(e.getLogEventOutSender().getPayload());
// comunicacion.setResponse(e.getLogEventInSender().getPayload());
// comunicacion.setException(e.toString());
// } catch (Exception e) {
// comunicacion.setException(e.toString());
// }
//
// comunicacionesVFBusiness.create(comunicacion);
//
// response.setComunicacion(comunicacion);
// }
//
// return response;
// } catch (JAXBException e) {
// throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
// }
// }
//
// @Nullable
// private ServiceResquestDTO generarServiceResquest(String idEmisorFactura, String nombreRazonEmisorFactura, VerifactuProcesoEnum proceso)
// throws BusinessException, RuleException, ApiException, JAXBException {
//
// RegistroVFDTO registroVFComunicar = new RegistroVFDTO();
//
// registroVFComunicar.setIdEmisorFactura(idEmisorFactura);
// registroVFComunicar.setProceso(proceso);
//
// List<RegistroVFDTO> listRegistroVFForComunicar = registrosVFBusiness.forComunicar(registroVFComunicar);
//
// ServiceResquestDTO serviceResquest = null;
//
// if (!listRegistroVFForComunicar.isEmpty()) {
// serviceResquest = new ServiceResquestDTO();
//
// serviceResquest.setListRegistroFactura(new ArrayList<>());
//
// for (RegistroVFDTO registroVFLoop : listRegistroVFForComunicar) {
// RegistroFacturaType registroFacturaType = new RegistroFacturaType();
//
// switch (registroVFLoop.getTipo()) {
// case ALTA:
// registroFacturaType
// .setRegistroAlta(XMLUtils.convertStringToObject(registroVFLoop.getXml(), RegistroFacturacionAltaTypeWrapper.class));
// break;
// case ANULACION:
// registroFacturaType.setRegistroAnulacion(
// XMLUtils.convertStringToObject(registroVFLoop.getXml(), RegistroFacturacionAnulacionTypeWrapper.class));
// break;
// default:
// throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
// String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, registroVFLoop.getTipo()));
// }
//
// serviceResquest.getListRegistroFactura().add(registroFacturaType);
// }
//
// serviceResquest.setCabecera(generarCabecera(idEmisorFactura, nombreRazonEmisorFactura));
// }
//
// return serviceResquest;
// }
//
// private CabeceraType generarCabecera(String idEmisorFactura, String nombreRazonEmisor) {
// CabeceraType cabecera = new CabeceraType();
//
// cabecera.setObligadoEmision(new PersonaFisicaJuridicaESType());
// cabecera.getObligadoEmision().setNombreRazon(nombreRazonEmisor);
// cabecera.getObligadoEmision().setNIF(idEmisorFactura);
//
// return cabecera;
// }
//
// /**
// * Obtiene la ultima configuración en VeriFactu para el cif indicado.
// */
// private SettingVFDTO findLastSettingVF(String cif) throws BusinessException, RuleException, ApiException {
// if (StringUtils.isBlank(cif))
// throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
// String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "cif"));
//
// SettingVFDTO filterSettingVF = new SettingVFDTO();
//
// if (StringUtils.startsWithIgnoreCase(cif, "ES"))
// filterSettingVF.setIdEmisorFactura(StringUtils.substring(cif, 2));
// else
// filterSettingVF.setIdEmisorFactura(cif);
//
// SettingVFDTO lastSettingVF = settingsVFBusiness.getLast(filterSettingVF);
//
// if (lastSettingVF == null)
// throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
// String.format("No existe configuración para el IdEmisorFactura %s", filterSettingVF.getIdEmisorFactura()));
//
// return lastSettingVF;
// }
//
// }
