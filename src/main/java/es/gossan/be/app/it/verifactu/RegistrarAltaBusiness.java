package es.gossan.be.app.it.verifactu;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.List;

import javax.annotation.Nullable;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;
import org.xml.sax.SAXException;

import es.aeat.suministroinformacion.SistemaInformaticoType;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuRegistroEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.eaet.verifacu.Signature;
import es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IDetectarAnomaliasRegistroBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.TipoAnomaliaEnum;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.versiones.business.IVersionesBusiness;
import es.gossan.kernel.versiones.dto.VersionesDTO;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Component("registrarAltaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RegistrarAltaBusiness implements IRegistrarBusiness {

    @Autowired
    private ISettingsVFBusiness settingsVFBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private INumSerieBIBusiness numSerieBIBusiness;
    @Autowired
    private IEmpresaBIBusiness empresaBIBusiness;
    @Autowired
    private IRegistrosVFBusiness registrosVFBusiness;
    @Autowired
    private IVersionesBusiness versionesBusiness;
    @Autowired
    @Qualifier("detectarAnomaliasRegistroFacturacionBusiness")
    private IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness;

    /**
     * @throws TrazabilidadException
     *             Si FechaHoraHusoGenRegistro del registro a crear es posterior a la hora actual del sistema.
     */
    @Override
    public void doAction(FacturaBIDTO factura, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException {
        try {
            validarFactura(factura, proceso);

            configFactura(factura);

            crearRegistro(factura, proceso);

            actualizarFactura(factura, proceso);
        } catch (JAXBException | IllegalAccessException | InvocationTargetException | TransformerException | XAdES4jException
                | ParserConfigurationException | SAXException | IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * @throws TrazabilidadException
     *             Si FechaHoraHusoGenRegistro del registro a crear es posterior a la hora actual del sistema.
     */
    private void crearRegistro(FacturaBIDTO factura, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, IllegalAccessException, InvocationTargetException, TransformerException,
            XAdES4jException, JAXBException, ParserConfigurationException, SAXException, IOException, TrazabilidadException {

        String idEmisorFactura = getIdEmisorFacturaFromCIFEmpresa(factura.getNumSerieBIDTO().getEmpresa().getCif());

        // Obtenemos el último registro del proceso para la empresa.
        RegistroVFDTO lastRegistro = findLastRegistroVF(idEmisorFactura, proceso);

        RegistroVFDTO registro = new RegistroVFDTO();

        registro.setId(registrosVFBusiness.getNextSequenceValue());
        registro.setIdEmisorFactura(idEmisorFactura);
        registro.setFactura(factura);
        registro.setFecha(new Date());
        registro.setProceso(proceso);
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setXml(generarXml(factura, idEmisorFactura, proceso, registro.getId().toString(), lastRegistro));
        registro.setRegistroAnterior(lastRegistro);

        trazabilidadFechasFutura(registro);

        registrosVFBusiness.create(registro);

        lastRegistro.setRegistroSiguiente(registro);

        registrosVFBusiness.modify(lastRegistro);
    }

    /**
     * Actualiza la factura estableciendo el estado del proceso.
     * 
     * @param factura
     *            Factura a actualizar.
     * @param proceso
     *            Proceso Verifactu.
     */
    private void actualizarFactura(FacturaBIDTO factura, VerifactuProcesoEnum proceso) throws BusinessException, RuleException, ApiException {
        switch (proceso) {
            case REGISTRO:
                factura.setVerifactuRegistroEstado(FacturaVerifactuRegistroEstadoEnum.REGISTRADA);
                break;
            case REQUERIMIENTO:
                factura.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_COMUNICAR);
                break;
            case REMISION:
                factura.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_COMUNICAR);
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, proceso));
        }

        facturaBIBusiness.modify(factura);
    }

    /**
     * Realizada todas las validaciones genérica requeridadas por los diferentes métodos sobre el objeto factura.
     * 
     * @param factura
     *            Factura a validar.
     * @param proceso
     *            Proceso Verifactu.
     */
    private void validarFactura(FacturaBIDTO factura, VerifactuProcesoEnum proceso) throws BusinessException {
        if (factura == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura"));

        if (factura.getNumSerieBIDTO() == null //
                || factura.getNumSerieBIDTO().getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.numSerieBIDTO.id"));

        if (factura.getTipDocum() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.TipDocum"));

        if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO //
                && StringUtils.isBlank(factura.getNumFacturaRetificada()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.NumFacturaRetificada"));

        if (!StringUtils.isNumeric(factura.getNumFacturaRetificada()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "factura.NumFacturaRetificada",
                            factura.getNumFacturaRetificada()));

        switch (proceso) {
            case REGISTRO:
                validarFacturaProcesoRegistro(factura);
                break;
            case REQUERIMIENTO:
                validarFacturaProcesoRequerimiento(factura);
                break;
            case REMISION:
                validarFacturaProcesoRemision(factura);
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, proceso));
        }
    }

    /**
     * Realizada todas las validaciones específicas del método remisionAlta sobre el objeto factura.
     */
    private void validarFacturaProcesoRemision(FacturaBIDTO factura) throws BusinessException {
        if (factura.getVerifactuRemisionEstado() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.verifactuRemisionEstado"));

        if (factura.getVerifactuRemisionEstado() != FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "factura.verifactuRemisionEstado",
                            factura.getVerifactuRemisionEstado()));
    }

    /**
     * Obtiene el último registro de remisión para la empresa para el proceso indicado.
     * 
     * @return Úlimo registro para el idEmisorFactura y proceso o {@code null} si no encuentra ninguno.
     */
    @Nullable
    private RegistroVFDTO findLastRegistroVF(String idEmisorFactura, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException {

        if (StringUtils.isBlank(idEmisorFactura))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "idEmisorFactura"));

        if (proceso == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "proceso"));

        RegistroVFDTO filterRegistro = new RegistroVFDTO();

        filterRegistro.setIdEmisorFactura(idEmisorFactura);
        filterRegistro.setProceso(proceso);

        return registrosVFBusiness.getLast(filterRegistro);
    }

    /**
     * Obtiene la factura anulada si el numFacturaRectificada es distinto de nulo.
     * 
     * @return Factura anulada o null si numFacturaRectificada es nulo.
     */
    private FacturaBIDTO findFacturaRectificada(@Nullable String numFacturaRectificada)
            throws NumberFormatException, BusinessException, RuleException, ApiException {
        if (StringUtils.isNoneBlank(numFacturaRectificada)) {
            FacturaBIDTO facturaRectificada = facturaBIBusiness.findById(new FacturaBIDTO(Long.parseLong(numFacturaRectificada)));

            if (facturaRectificada == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Factura %s no encontrada", numFacturaRectificada));

            return facturaRectificada;
        } else {
            return null;
        }
    }

    /**
     * Obtiene el ID del emisor de una factura a partir del CIF de una empresa.
     *
     * Esta función asume que el CIF de una empresa española comienza con "ES". Si es así, se elimina el prefijo "ES" y se devuelve el resto del CIF
     * como ID del emisor. En caso contrario, se devuelve el CIF completo.
     *
     * @param cif
     *            El CIF de la empresa.
     * @return El ID del emisor de la factura.
     */
    private String getIdEmisorFacturaFromCIFEmpresa(String cif) {
        if (StringUtils.startsWithIgnoreCase(cif, "ES"))
            return StringUtils.substring(cif, 2);
        else
            return cif;
    }

    /**
     * Obtiene la ultima configuración en VeriFactu para el cif indicado.
     */
    private SettingVFDTO findLastSetting(String idEmisorFactura) throws BusinessException, RuleException, ApiException {

        SettingVFDTO lastSetting = new SettingVFDTO();

        lastSetting.setIdEmisorFactura(idEmisorFactura);

        lastSetting = settingsVFBusiness.getLast(lastSetting);

        if (lastSetting == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format("No existe configuración para el IdEmisorFactura %s", idEmisorFactura));

        return lastSetting;
    }

    /**
     * Obtiene la empresa indicada en el parámetro empresa.
     */
    private EmpresaBIDTO findEmpresa(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
        if (empresa == null //
                || empresa.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "empresa.id"));

        EmpresaBIDTO empresaBuscada = empresaBIBusiness.findById(empresa);

        if (empresaBuscada == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Empresa %s encontrada", empresa.getId()));

        return empresaBuscada;
    }

    /**
     * Obtiene la serie indicada en el parámetro serie
     */
    private NumSerieBIDTO findSerie(NumSerieBIDTO serie) throws BusinessException, RuleException, ApiException {
        if (serie == null //
                || serie.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "serie.id"));

        NumSerieBIDTO serieBuscada = numSerieBIBusiness.findById(serie);

        if (serieBuscada == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Serie %s encontrada", serie.getId()));

        return serieBuscada;
    }

    /**
     * Realizada todas las validaciones específicas del método remisionAlta sobre el objeto factura.
     */
    private void validarFacturaProcesoRegistro(FacturaBIDTO factura) throws BusinessException {
        if (factura.getVerifactuRegistroEstado() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.verifactuRegistroEstado"));

        if (factura.getVerifactuRegistroEstado() != FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "factura.verifactuRegistroEstado",
                            factura.getVerifactuRegistroEstado()));
    }

    /**
     * Realizada todas las validaciones específicas del método remisionAlta sobre el objeto factura.
     */
    private void validarFacturaProcesoRequerimiento(FacturaBIDTO factura) throws BusinessException {
        if (factura.getVerifactuRequerimientoEstado() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.verifactuRequerimientoEstado"));

        if (factura.getVerifactuRequerimientoEstado() != FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "factura.verifactuRequerimientoEstado",
                            factura.getVerifactuRequerimientoEstado()));
    }

    private void configFactura(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {
        // Obtenemos la información de la serie.
        factura.setNumSerieBIDTO(findSerie(factura.getNumSerieBIDTO()));

        // Obtenemos la información de la empresa.
        factura.getNumSerieBIDTO().setEmpresa(findEmpresa(factura.getNumSerieBIDTO().getEmpresa()));
    }

    private RegistroFacturacionAltaTypeWrapper generarRegistroFacturacionAltaTypeWrapper(FacturaBIDTO factura, VerifactuProcesoEnum proceso,
            String refExterna, @Nullable RegistroVFDTO lastRegistro) throws BusinessException, RuleException, ApiException {

        // Obtenemos la factura rectificada.
        FacturaBIDTO facturaRectificada = findFacturaRectificada(factura.getNumFacturaRetificada());

        VersionesDTO versiones = versionesBusiness.getLastVersion();

        SistemaInformaticoType sistemaInformaticoType = SistemaInformatico.generar(versiones.getVersion()); // TODO Pendiente de revisar

        RegistroVFDTO registroVFFilter = new RegistroVFDTO();

        registroVFFilter.setFactura(factura);
        registroVFFilter.setProceso(proceso);

        List<RegistroVFDTO> listRegistroFactura = registrosVFBusiness.find(registroVFFilter);

        return RegistroFacturacionAlta.generar(factura, sistemaInformaticoType, refExterna, listRegistroFactura, lastRegistro, facturaRectificada);
    }

    /**
     * Genera una cadena con el XML del registro correspondiente a la factura y proceso.
     * 
     * @param factura
     *            Factura de la que queremos obtener el XML del registro.
     * @param idEmisorFactura
     *            Identificador emisor de la factura.
     * @param proceso
     *            Proceso Verifactu para el que queremos obtner el XML del registro.
     * @return
     */
    private String generarXml(FacturaBIDTO factura, String idEmisorFactura, VerifactuProcesoEnum proceso, String refExterna,
            @Nullable RegistroVFDTO lastRegistro)
            throws BusinessException, RuleException, ApiException, IllegalAccessException, InvocationTargetException, TransformerException,
            XAdES4jException, JAXBException, ParserConfigurationException, SAXException, IOException {

        // Obtenemos la última configuración para la empresa.
        SettingVFDTO lastSetting = findLastSetting(idEmisorFactura);

        RegistroFacturacionAltaTypeWrapper registroFacturacionAltaTypeWrapper = generarRegistroFacturacionAltaTypeWrapper(factura, proceso,
                refExterna, lastRegistro);

        switch (proceso) {
            case REGISTRO, REQUERIMIENTO:
                Signature signature = new Signature("PKCS12", lastSetting.getCertificadoRuta(), lastSetting.getCertificadoPass());
                return XMLUtils.convertDocumentToString(signature.signRegistroFacturacionAlta(registroFacturacionAltaTypeWrapper));
            case REMISION:
                return XMLUtils.convertObjectToString(registroFacturacionAltaTypeWrapper);
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, proceso));
        }
    }

    /**
     * Verifica que la propiedad 'FechaHoraHusoGenRegistro' no sea posterior a la hora actual del sistema.
     * 
     * @param registro
     *            Registro a verificar.
     * @throws TrazabilidadException
     *             Si FechaHoraHusoGenRegistro es posterior a la hora actual del sistema.
     */
    private void trazabilidadFechasFutura(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException, TrazabilidadException {
        if (detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro))
            throw new TrazabilidadException(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_FUTURA, registro.toString());
    }
}
