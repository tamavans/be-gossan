package es.gossan.be.app.it.verifactu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriterialDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuRegistroEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner.KeyStoreType;
import es.gossan.it.aeat.verifactu.SignaturePolicy;
import es.gossan.it.aeat.verifactu.suministroinformacion.SistemaInformaticoType;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaConceptoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IDetectarAnomaliasRegistroBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISistemaInformaticoBusiness;
import es.gossan.kernel.app.it.verifactu.business.TipoAnomaliaEnum;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Component
@RequestScope
@Transactional(rollbackFor = { BusinessInternalException.class, TrazabilidadException.class }, propagation = Propagation.REQUIRED)
public class RegistrarAltaBusiness implements IRegistrarBusiness {

    private final IFacturaBIBusiness facturaBIBusiness;
    private final INumSerieBIBusiness numSerieBIBusiness;
    private final IEmpresaBIBusiness empresaBIBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness;
    private final ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness;
    private final IFacturaConceptoBIBusiness facturaConceptoBIBusiness;

    @Autowired
    public RegistrarAltaBusiness(//
            IFacturaBIBusiness facturaBIBusiness, //
            INumSerieBIBusiness numSerieBIBusiness, //
            IEmpresaBIBusiness empresaBIBusiness, //
            IRegistrosVFBusiness registrosVFBusiness, //
            IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness, //
            ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness, //
            IFacturaConceptoBIBusiness facturaConceptoBIBusiness //
    ) {
        this.facturaBIBusiness = facturaBIBusiness;
        this.numSerieBIBusiness = numSerieBIBusiness;
        this.empresaBIBusiness = empresaBIBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
        this.detectarAnomaliasRegistroFacturacionBusiness = detectarAnomaliasRegistroFacturacionBusiness;
        this.sistemaInformaticoBusiness = sistemaInformaticoBusiness;
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    /**
     * Genera el registro para VeriFactua de hasta 1000 facturas.
     * 
     * @return Lista de registros generados.
     * @throws TrazabilidadException
     *             Si FechaHoraHusoGenRegistro del registro a crear es posterior a la hora actual del sistema.
     */
    @Override
    public List<RegistroVFDTO> doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException {
        try {
            List<RegistroVFDTO> listRegistrosGenerados = new ArrayList<>();

            NumSerieBIDTO numSerieFilter = new NumSerieBIDTO();

            numSerieFilter.setEmpresa(empresa);

            List<NumSerieBIDTO> listNumSerie = numSerieBIBusiness.find(numSerieFilter);

            for (NumSerieBIDTO numSerieLoop : listNumSerie) {

                numSerieLoop.setEmpresa(empresa);

                FacturaBICriterialDTO facturaFilter = new FacturaBICriterialDTO();

                facturaFilter.setNumSerieBIDTO(numSerieLoop);
                facturaFilter.setLimit(1000l);

                switch (proceso) {
                    case REGISTRO:
                        facturaFilter.setVerifactuRegistroEstado(FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR);
                        break;
                    case REQUERIMIENTO:
                        facturaFilter.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                        break;
                    case REMISION:
                        facturaFilter.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                        break;
                    default:
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                                String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, proceso));
                }

                List<FacturaBIDTO> listFacturaPedienteRegistrar = facturaBIBusiness.find(facturaFilter);

                if (listFacturaPedienteRegistrar != null && !listFacturaPedienteRegistrar.isEmpty()) {
                    Iterator<FacturaBIDTO> iteratorFacturaPendienteRegistrar = listFacturaPedienteRegistrar.iterator();

                    while (iteratorFacturaPendienteRegistrar.hasNext()) {
                        FacturaBIDTO facturaLoop = iteratorFacturaPendienteRegistrar.next();

                        facturaLoop.setNumSerieBIDTO(numSerieLoop);
                        facturaLoop.setConceptos(facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(facturaLoop.getId())));

                        validarFactura(facturaLoop, proceso);

                        configFactura(facturaLoop);

                        listRegistrosGenerados.add(crearRegistro(facturaLoop, proceso, listRegistrosGenerados));

                        actualizarFactura(facturaLoop, proceso);

                        iteratorFacturaPendienteRegistrar.remove();
                    }
                }
            }

            return listRegistrosGenerados;
        } catch (JAXBException | TransformerException | XAdES4jException | ParserConfigurationException | SAXException | IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * @throws TrazabilidadException
     *             Si FechaHoraHusoGenRegistro del registro a crear es posterior a la hora actual del sistema.
     */
    private RegistroVFDTO crearRegistro(FacturaBIDTO factura, VerifactuProcesoEnum proceso, List<RegistroVFDTO> listRegistrosGenerados)
            throws BusinessException, RuleException, ApiException, TransformerException, XAdES4jException, JAXBException,
            ParserConfigurationException, SAXException, IOException, TrazabilidadException {

        // Obtenemos el último registro del proceso para la empresa.

        RegistroVFDTO lastRegistro;

        if (listRegistrosGenerados.isEmpty())
            lastRegistro = findLastRegistroVF(factura.getNumSerieBIDTO().getEmpresa(), proceso);
        else
            lastRegistro = listRegistrosGenerados.get(listRegistrosGenerados.size() - 1);

        RegistroVFDTO registro = new RegistroVFDTO();

        registro.setId(registrosVFBusiness.getNextSequenceValue());
        registro.setEmpresa(factura.getNumSerieBIDTO().getEmpresa());
        registro.setFactura(factura);
        registro.setFecha(new Date());
        registro.setProceso(proceso);
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setXml(generarXml(factura, factura.getNumSerieBIDTO().getEmpresa(), proceso, registro.getId().toString(), lastRegistro));
        registro.setRegistroAnterior(lastRegistro);

        trazabilidadFechasFutura(registro);

        registrosVFBusiness.create(registro);

        // El primer registro que se cree no puede registro anterior
        if (lastRegistro != null) {
            lastRegistro.setRegistroSiguiente(registro);

            registrosVFBusiness.modify(lastRegistro);
        }

        return registro;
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

        if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO) {
            if (StringUtils.isBlank(factura.getNumFacturaRetificada())) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.NumFacturaRetificada"));
            } else if (!StringUtils.isNumeric(factura.getNumFacturaRetificada())) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "factura.NumFacturaRetificada",
                                factura.getNumFacturaRetificada()));
            }
        }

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
    private RegistroVFDTO findLastRegistroVF(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException {

        if (empresa == null || empresa.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "empresa"));

        if (proceso == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "proceso"));

        RegistroVFDTO filterRegistro = new RegistroVFDTO();

        filterRegistro.setEmpresa(empresa);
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

        SistemaInformaticoType sistemaInformaticoType = sistemaInformaticoBusiness.generar();

        RegistroVFCriteriaDTO registroVFFilter = new RegistroVFCriteriaDTO();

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
    private String generarXml(FacturaBIDTO factura, EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, String refExterna,
            @Nullable RegistroVFDTO lastRegistro) throws BusinessException, RuleException, ApiException, TransformerException, XAdES4jException,
            JAXBException, ParserConfigurationException, SAXException, IOException {

        RegistroFacturacionAltaTypeWrapper registroFacturacionAltaTypeWrapper = generarRegistroFacturacionAltaTypeWrapper(factura, proceso,
                refExterna, lastRegistro);

        switch (proceso) {
            case REGISTRO, REQUERIMIENTO:
                XadesEpesEnvelopedSigner xadesEpesEnvelopedSigner = new XadesEpesEnvelopedSigner(KeyStoreType.PKCS12, empresa.getCertificadoRuta(),
                        empresa.getCertificadoPass(), SignaturePolicy.IDENTIFIER, SignaturePolicy.getDocumentStream(),
                        SignaturePolicy.DOCUMENT_LOCATION_URL);
                return XMLUtils
                        .convertDocumentToString(xadesEpesEnvelopedSigner.sign(XMLUtils.convertObjecToDocument(registroFacturacionAltaTypeWrapper)));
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
        if (!detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro))
            throw new TrazabilidadException(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_FUTURA, registro.toString());
    }
}
