package es.gossan.be.app.it.verifactu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriteriaDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuRegistroEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.helpers.validations.ValidationUtils;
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
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.ge.direccion.business.IPaisGEBusiness;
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
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import xades4j.XAdES4jException;

@Component
@RequestScope
@Transactional(rollbackFor = { BusinessInternalException.class, TrazabilidadException.class }, propagation = Propagation.REQUIRED)
public class RegistrarAltaBusiness implements IRegistrarBusiness {

    @Data
    @SuperBuilder
    @NoArgsConstructor
    public static class RegistrarAltaDTO {
        private List<RegistroVFDTO> registros;
        private String refRequerimiento;
        private Boolean finRequerimiento; // No hay mas registros para el requerimiento.
    }

    private static final String KEY_VALUE = "%s=%s";
    private static final String FACTURA = "factura";
    private static final String PROCESO = "proceso";
    private static final String EMPRESA = "empresa";

    private static final long REGISTROS_POR_COMUNICACION = 1000l;
    private static final long MAX_SEGUNDOS_PROCESADO_COMUNICACION = 180l; // La AEAT solo permite 240 segundos de desfase entre la hora asignada a los
                                                                          // registros y la hora en la que se comunica. Establecemos 180 segundos como
                                                                          // tiempo máximo de procesado, dejando tiempo suficiente para la
                                                                          // comunicación.

    private final IFacturaBIBusiness facturaBIBusiness;
    private final INumSerieBIBusiness numSerieBIBusiness;
    private final IEmpresaBIBusiness empresaBIBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness;
    private final ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness;
    private final IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private final IClienteCCBusiness clienteCCBusiness;
    private final IPaisGEBusiness paisGEBusiness;

    @Autowired
    public RegistrarAltaBusiness(//
            IFacturaBIBusiness facturaBIBusiness, //
            INumSerieBIBusiness numSerieBIBusiness, //
            IEmpresaBIBusiness empresaBIBusiness, //
            IRegistrosVFBusiness registrosVFBusiness, //
            IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness, //
            ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness, //
            IFacturaConceptoBIBusiness facturaConceptoBIBusiness, //
            IClienteCCBusiness clienteCCBusiness, //
            IPaisGEBusiness paisGEBusiness //
    ) {
        super();

        this.facturaBIBusiness = facturaBIBusiness;
        this.numSerieBIBusiness = numSerieBIBusiness;
        this.empresaBIBusiness = empresaBIBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
        this.detectarAnomaliasRegistroFacturacionBusiness = detectarAnomaliasRegistroFacturacionBusiness;
        this.sistemaInformaticoBusiness = sistemaInformaticoBusiness;
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
        this.clienteCCBusiness = clienteCCBusiness;
        this.paisGEBusiness = paisGEBusiness;
    }

    /**
     * Genera el registro para VeriFactu de hasta 1000 facturas.
     * 
     * @return Lista de registros generados.
     */
    @Override
    public RegistrarAltaDTO doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException {
        try {
            Objects.requireNonNull(empresa, EMPRESA);
            Objects.requireNonNull(proceso, PROCESO);

            List<RegistroVFDTO> listRegistrosGenerados = new ArrayList<>();

            NumSerieBIDTO numSerieFilter = new NumSerieBIDTO();

            numSerieFilter.setEmpresa(empresa);

            List<NumSerieBIDTO> listNumSerie = numSerieBIBusiness.find(numSerieFilter);

            String refRequerimiento = null;
            Boolean finRequerimiento = null;
            List<FacturaBIDTO> listFacturaPedienteRegistrar;

            if (listNumSerie != null && !listNumSerie.isEmpty()) {

                Map<Long, NumSerieBIDTO> mapNumSerie = listNumSerie.stream().collect(Collectors.toMap(NumSerieBIDTO::getId, s -> {
                    s.setEmpresa(empresa);
                    return s;
                }));

                FacturaBICriteriaDTO facturaFilter = new FacturaBICriteriaDTO();

                facturaFilter.setNumSeries(listNumSerie);

                switch (proceso) {
                    case REGISTRO:
                        facturaFilter.setVerifactuRegistroEstado(FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR);
                        facturaFilter.setLimit(REGISTROS_POR_COMUNICACION);
                        listFacturaPedienteRegistrar = facturaBIBusiness.find(facturaFilter);
                        break;
                    case REQUERIMIENTO:
                        // Realizamos una primera búsqueda para obtener una referencia de requerimiento
                        facturaFilter.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                        facturaFilter.setLimit(1l);
                        listFacturaPedienteRegistrar = facturaBIBusiness.find(facturaFilter);

                        if (!listFacturaPedienteRegistrar.isEmpty()) {
                            if (StringUtils.isBlank(listFacturaPedienteRegistrar.get(0).getVerifactuRefRequerimiento())) {
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                        String.format("Una factura para %s tiene que tener asociado una referencia de requerimiento",
                                                VerifactuProcesoEnum.REQUERIMIENTO));
                            } else {
                                // Almacenamos el requerimiento, éste se asociará a la comunicación.
                                refRequerimiento = listFacturaPedienteRegistrar.get(0).getVerifactuRefRequerimiento();
                            }

                            // Hacemos una segunda búsqueda para obtener las facturas del requerimiento
                            facturaFilter.setVerifactuRefRequerimiento(refRequerimiento);
                            facturaFilter.setLimit(REGISTROS_POR_COMUNICACION + 1);
                            listFacturaPedienteRegistrar = facturaBIBusiness.find(facturaFilter);

                            // Si el listado devuelto tiene REGISTROS_POR_COMUNICACION o menos, esta será la última comunicación del requerimiento
                            finRequerimiento = listFacturaPedienteRegistrar.size() <= REGISTROS_POR_COMUNICACION;
                        }
                        break;
                    case REMISION:
                        facturaFilter.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                        facturaFilter.setLimit(REGISTROS_POR_COMUNICACION);
                        listFacturaPedienteRegistrar = facturaBIBusiness.find(facturaFilter);
                        break;
                    default:
                        throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, proceso));
                }

                if (!listFacturaPedienteRegistrar.isEmpty()) {
                    long inicioProcesado = System.currentTimeMillis();

                    Iterator<FacturaBIDTO> iteratorFacturaPendienteRegistrar = listFacturaPedienteRegistrar.iterator();

                    while (listRegistrosGenerados.size() <= REGISTROS_POR_COMUNICACION && iteratorFacturaPendienteRegistrar.hasNext()) {

                        // Si ha transcuridado el tiempo máximo de procesado salimos
                        if (((System.currentTimeMillis() - inicioProcesado) / 1000) >= MAX_SEGUNDOS_PROCESADO_COMUNICACION)
                            break;

                        FacturaBIDTO facturaLoop = iteratorFacturaPendienteRegistrar.next();

                        facturaLoop.setNumSerieBIDTO(mapNumSerie.get(facturaLoop.getNumSerieBIDTO().getId()));

                        validarFactura(facturaLoop, proceso);

                        configFactura(facturaLoop);

                        listRegistrosGenerados.add(crearRegistro(facturaLoop, proceso, listRegistrosGenerados));

                        actualizarFactura(facturaLoop, proceso);

                        iteratorFacturaPendienteRegistrar.remove();
                    }
                }
            }

            return RegistrarAltaDTO.builder().registros(listRegistrosGenerados).refRequerimiento(refRequerimiento).finRequerimiento(finRequerimiento)
                    .build();
        } catch (JAXBException | TransformerException | XAdES4jException | ParserConfigurationException | SAXException | IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Crear un registro VeriFactu a partir de una factura y un proceso.
     */
    private RegistroVFDTO crearRegistro(FacturaBIDTO factura, VerifactuProcesoEnum proceso, List<RegistroVFDTO> listRegistrosGenerados)
            throws BusinessException, RuleException, ApiException, TransformerException, XAdES4jException, JAXBException,
            ParserConfigurationException, SAXException, IOException, TrazabilidadException {

        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getNumSerieBIDTO(), "factura.numSerieBIDTO");
        Objects.requireNonNull(factura.getNumSerieBIDTO().getEmpresa(), "factura.numSerieBIDTO.empresa");
        Objects.requireNonNull(proceso, PROCESO);
        Objects.requireNonNull(listRegistrosGenerados, "listRegistrosGenerados");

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
     * @param factura
     *            Factura a validar.
     * @param proceso
     *            Proceso Verifactu.
     */
    private void actualizarFactura(FacturaBIDTO factura, VerifactuProcesoEnum proceso) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(proceso, PROCESO);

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
                throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, proceso));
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
    private void validarFactura(FacturaBIDTO factura, VerifactuProcesoEnum proceso) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getTipDocum(), "factura.tipDocum");
        Objects.requireNonNull(proceso, PROCESO);

        if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO) {
            Objects.requireNonNull(factura.getNumFactref(), "factura.numFactref");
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
                throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, proceso));
        }
    }

    /**
     * Realizada todas las validaciones específicas del método remisionAlta sobre el objeto factura.
     */
    private void validarFacturaProcesoRemision(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getVerifactuRemisionEstado(), "factura.verifactuRemisionEstado");

        if (factura.getVerifactuRemisionEstado() != FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR)
            throw new IllegalArgumentException(String.format("factura.verifactuRemisionEstado=%s", factura.getVerifactuRemisionEstado()));
    }

    /**
     * Obtiene el último registro de remisión para la empresa para el proceso indicado.
     * 
     * @return Úlimo registro para el idEmisorFactura y proceso o {@code null} si no encuentra ninguno.
     */
    @Nullable
    private RegistroVFDTO findLastRegistroVF(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), "empresa.id");
        Objects.requireNonNull(proceso, PROCESO);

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
    private FacturaBIDTO findFacturaRectificada(@Nullable Long numFacturaRectificada)
            throws NumberFormatException, BusinessException, RuleException, ApiException {

        if (numFacturaRectificada != null) {
            FacturaBIDTO facturaRectificada = facturaBIBusiness.findById(new FacturaBIDTO(numFacturaRectificada));
            facturaRectificada.setNumSerieBIDTO(numSerieBIBusiness.findById(facturaRectificada.getNumSerieBIDTO()));
            facturaRectificada.getNumSerieBIDTO().setEmpresa(empresaBIBusiness.findById(facturaRectificada.getNumSerieBIDTO().getEmpresa()));
            return facturaRectificada;
        } else {
            return null;
        }
    }

    /**
     * Realizada todas las validaciones específicas del método remisionAlta sobre el objeto factura.
     */
    private void validarFacturaProcesoRegistro(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getVerifactuRegistroEstado(), "factura.verifactuRegistroEstado");

        if (factura.getVerifactuRegistroEstado() != FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR)
            throw new IllegalArgumentException(String.format("factura.getVerifactuRegistroEstado=%s", factura.getVerifactuRegistroEstado()));
    }

    /**
     * Realizada todas las validaciones específicas del método remisionAlta sobre el objeto factura.
     */
    private void validarFacturaProcesoRequerimiento(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getVerifactuRequerimientoEstado(), "factura.verifactuRequerimientoEstado");

        if (factura.getVerifactuRequerimientoEstado() != FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR)
            throw new IllegalArgumentException(String.format("factura.verifactuRequerimientoEstado=%s", factura.getVerifactuRequerimientoEstado()));
    }

    /**
     * Establece propiedades necesarias para la operativa de la clase y que no están disponibles en el DTO.
     */
    private void configFactura(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getNumSerieBIDTO(), "factura.numSerieBIDTO");
        Objects.requireNonNull(factura.getCodCliente(), "factura.codCliente");

        // Obtenemos los conceptos.
        factura.setConceptos(facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(factura.getId())));

        // Obtenemos la información de la serie.
        factura.setNumSerieBIDTO(numSerieBIBusiness.findById(factura.getNumSerieBIDTO()));

        // Obtenemos la información de la empresa.
        factura.getNumSerieBIDTO().setEmpresa(empresaBIBusiness.findById(factura.getNumSerieBIDTO().getEmpresa()));

        // Obtenemos el cliente.
        factura.setClienteDTO(clienteCCBusiness.findById(new ClienteCCDTO(factura.getCodCliente())));

        // Obtenemos la nacionalidad del cliente.
        if (factura.getClienteDTO().getNacionalidad() != null)
            factura.getClienteDTO().setNacionalidad(paisGEBusiness.findById(factura.getClienteDTO().getNacionalidad()));
    }

    private RegistroFacturacionAltaTypeWrapper generarRegistroFacturacionAltaTypeWrapper(FacturaBIDTO factura, VerifactuProcesoEnum proceso,
            String refExterna, @Nullable RegistroVFDTO lastRegistro) throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(proceso, PROCESO);
        ValidationUtils.requireNonBlank(refExterna, "refExterna");

        // Obtenemos la factura rectificada.
        FacturaBIDTO facturaRectificada = findFacturaRectificada(factura.getNumFactref());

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
     * @return Cadena con el XML del registro correspondiente a la factura y proceso
     */
    private String generarXml(FacturaBIDTO factura, EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, String refExterna,
            @Nullable RegistroVFDTO lastRegistro) throws BusinessException, RuleException, ApiException, TransformerException, XAdES4jException,
            JAXBException, ParserConfigurationException, SAXException, IOException {

        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getCertificadoNombre(), "empresa.certificadoNombre");
        Objects.requireNonNull(empresa.getCertificadoPass(), "empresa.certificadoPass");
        Objects.requireNonNull(proceso, PROCESO);
        ValidationUtils.requireNonBlank(refExterna, "refExterna");

        RegistroFacturacionAltaTypeWrapper registroFacturacionAltaTypeWrapper = generarRegistroFacturacionAltaTypeWrapper(factura, proceso,
                refExterna, lastRegistro);

        switch (proceso) {
            case REGISTRO, REQUERIMIENTO:
                XadesEpesEnvelopedSigner xadesEpesEnvelopedSigner = new XadesEpesEnvelopedSigner(KeyStoreType.PKCS12,
                        empresaBIBusiness.getCertificadoRuta(empresa).toString(), empresa.getCertificadoPass(), SignaturePolicy.IDENTIFIER,
                        SignaturePolicy.getDocumentStream(), SignaturePolicy.DOCUMENT_LOCATION_URL);
                return XMLUtils
                        .convertDocumentToString(xadesEpesEnvelopedSigner.sign(XMLUtils.convertObjecToDocument(registroFacturacionAltaTypeWrapper)));
            case REMISION:
                return XMLUtils.convertObjectToString(registroFacturacionAltaTypeWrapper);
            default:
                throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, proceso));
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
        Objects.requireNonNull(registro, "registro");

        if (!detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro))
            throw new TrazabilidadException(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_FUTURA, registro.toString());
    }
}
