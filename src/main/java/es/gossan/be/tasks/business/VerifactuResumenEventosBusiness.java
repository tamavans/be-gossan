package es.gossan.be.tasks.business;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner.KeyStoreType;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.SignaturePolicy;
import es.gossan.it.aeat.verifactu.eventossif.DatosPropiosEventoType;
import es.gossan.it.aeat.verifactu.eventossif.EncadenamientoType;
import es.gossan.it.aeat.verifactu.eventossif.EventoType;
import es.gossan.it.aeat.verifactu.eventossif.IDOtroType;
import es.gossan.it.aeat.verifactu.eventossif.PersonaFisicaJuridicaESType;
import es.gossan.it.aeat.verifactu.eventossif.RegEventoAntType;
import es.gossan.it.aeat.verifactu.eventossif.RegistroEvento;
import es.gossan.it.aeat.verifactu.eventossif.ResumenEventosType;
import es.gossan.it.aeat.verifactu.eventossif.SiNoType;
import es.gossan.it.aeat.verifactu.eventossif.SistemaInformaticoType;
import es.gossan.it.aeat.verifactu.eventossif.TipoEventoAgrType;
import es.gossan.it.aeat.verifactu.format.DateTimeFormat;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IEventosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISistemaInformaticoBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.util.FSync;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VerifactuResumenEventosBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(VerifactuResumenEventosBusiness.class);

    private static final FSync<ConnectionProfileEnum, ConnectionProfileEnum, Object> runSync = new FSync<>();

    private static final Integer PLAZO_DIAS_REENVIO_NOTIFICACION = -7;
    private static final String ID_VERSION = "1.0"; // Lista L15E de Verifactu, buscar y reemplazar cuando cambie
    private static final String TIPO_HUELLA = "SHA256"; // Lista L12E de Verifactu

    private final IContextApp contextApp;
    private final IEmpresaBIBusiness empresaBIBusiness;
    private final IEventosVFBusiness eventosVFBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IExcepcionesVFBusiness excepcionesVFBusiness;
    private final IMailBusiness mailBusiness;
    private final ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness;
    private final ISettingsVFBusiness settingsVFBusiness;

    @Autowired
    public VerifactuResumenEventosBusiness(//
            IContextApp contextApp, //
            IEmpresaBIBusiness empresaBIBusiness, //
            IEventosVFBusiness eventosVFBusiness, //
            IRegistrosVFBusiness registrosVFBusiness, //
            IExcepcionesVFBusiness excepcionesVFBusiness, //
            IMailBusiness mailBusiness, //
            ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness, //
            ISettingsVFBusiness settingsVFBusiness //
    ) {
        super();
        this.contextApp = contextApp;
        this.empresaBIBusiness = empresaBIBusiness;
        this.eventosVFBusiness = eventosVFBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
        this.excepcionesVFBusiness = excepcionesVFBusiness;
        this.mailBusiness = mailBusiness;
        this.sistemaInformaticoBusiness = sistemaInformaticoBusiness;
        this.settingsVFBusiness = settingsVFBusiness;
    }

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            runSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {
                logger.info("Inicio perfil {}.", connectionProfile.name());

                doAction();
                notificarExcepciones();

                logger.info("Fin perfil {}.", connectionProfile.name());

                return null;
            });
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void doAction() throws BusinessException, RuleException, ApiException {

        logger.info("--- RESUMEN DE EVENTOS: INICIO del proceso de resumen de eventos ---");

        EmpresaBIDTO empresa = null;

        try {
            List<EmpresaBIDTO> listEmpresaAll = empresaBIBusiness.findAll(null);

            for (EmpresaBIDTO empresaLoop : listEmpresaAll) {
                empresa = empresaLoop;
                doActionEmpresa(empresa);
            }

        } catch (Exception e) {
            tratarException(e, empresa, ExcepcionVFTipoEnum.DESCONOCIDA);
        }
    }

    private void doActionEmpresa(EmpresaBIDTO empresa) throws BusinessException {

        try {
            if (ejecucionBloqueada(empresa))
                return;

            EventoVFDTO filterEvento = new EventoVFDTO();
            filterEvento.setEmpresa(empresa);
            List<EventoVFDTO> listEventos = eventosVFBusiness.getEventosResumen(filterEvento);

            RegistroVFDTO filterRegistro = new RegistroVFDTO();
            filterRegistro.setEmpresa(empresa);
            List<RegistroVFDTO> listRegistros = registrosVFBusiness.getRegistrosResumen(filterRegistro);

            crearResumenEventos(empresa, listEventos, listRegistros);

        } catch (Exception e) {
            tratarException(e, empresa, ExcepcionVFTipoEnum.ERROR_RESUMEN_EVENTOS);
        }
    }

    private List<TipoEventoAgrType> setDatosResumenEventos(List<EventoVFDTO> listEventos) throws BusinessException {

        logger.info("--- RESUMEN DE EVENTOS: Recopilando información de EventosVF para el resumen de eventos ---");

        List<TipoEventoAgrType> listTipoEvento = new ArrayList<>();

        Integer totalInicioFuncionamientoNoVerifactu = 0;
        Integer totalFinFuncionamientoNoVerifactu = 0;
        Integer totalLanzamientoProcesoDeteccionAnomaliasRegistros = 0;
        Integer totalDeteccionAnomaliasRegistros = 0;
        Integer totalLanzamientoProcesoDeteccionAnomaliasEventos = 0;
        Integer totalDeteccionAnomaliasEventos = 0;
        Integer totalResaturacionCopiaSeguridad = 0;
        Integer totalExportacionRegistros = 0;
        Integer totalExportacionEventos = 0;
        Integer totalResumenEventos = 0;
        Integer totalOtrosEventos = 0;

        for (EventoVFDTO evento : listEventos) {
            switch (evento.getTipo()) {
                case INICIO_FUNCIONAMIENTO_NO_VERIFACTU:
                    totalInicioFuncionamientoNoVerifactu++;
                    break;
                case FIN_FUNCIONAMIENTO_NO_VERIFACTU:
                    totalFinFuncionamientoNoVerifactu++;
                    break;
                case LANZAMIENTO_PROCESO_DETECCION_ANOMALIAS_REGISTROS:
                    totalLanzamientoProcesoDeteccionAnomaliasRegistros++;
                    break;
                case DETECCION_ANOMALIAS_REGISTROS:
                    totalDeteccionAnomaliasRegistros++;
                    break;
                case LANZAMIENTO_PROCESO_DETECCION_ANOMALIAS_EVENTOS:
                    totalLanzamientoProcesoDeteccionAnomaliasEventos++;
                    break;
                case DETECCION_ANOMALIAS_EVENTOS:
                    totalDeteccionAnomaliasEventos++;
                    break;
                case RESTAURACION_COPIA_SEGURIDAD:
                    totalResaturacionCopiaSeguridad++;
                    break;
                case EXPORTACION_REGISTROS:
                    totalExportacionRegistros++;
                    break;
                case EXPORTACION_EVENTOS:
                    totalExportacionEventos++;
                    break;
                case RESUMEN_EVENTOS:
                    totalResumenEventos++;
                    break;
                case OTROS_EVENTOS:
                    totalOtrosEventos++;
                    break;
                default:
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Tipo de evento no válido");
            }

        }

        agregarEvento(listTipoEvento, EventoVFTipoEnum.INICIO_FUNCIONAMIENTO_NO_VERIFACTU, totalInicioFuncionamientoNoVerifactu);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.FIN_FUNCIONAMIENTO_NO_VERIFACTU, totalFinFuncionamientoNoVerifactu);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.LANZAMIENTO_PROCESO_DETECCION_ANOMALIAS_REGISTROS,
                totalLanzamientoProcesoDeteccionAnomaliasRegistros);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.DETECCION_ANOMALIAS_REGISTROS, totalDeteccionAnomaliasRegistros);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.LANZAMIENTO_PROCESO_DETECCION_ANOMALIAS_EVENTOS,
                totalLanzamientoProcesoDeteccionAnomaliasEventos);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.DETECCION_ANOMALIAS_EVENTOS, totalDeteccionAnomaliasEventos);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.RESTAURACION_COPIA_SEGURIDAD, totalResaturacionCopiaSeguridad);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.EXPORTACION_REGISTROS, totalExportacionRegistros);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.EXPORTACION_EVENTOS, totalExportacionEventos);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.RESUMEN_EVENTOS, totalResumenEventos);
        agregarEvento(listTipoEvento, EventoVFTipoEnum.OTROS_EVENTOS, totalOtrosEventos);

        return listTipoEvento;
    }

    private void agregarEvento(List<TipoEventoAgrType> lista, EventoVFTipoEnum tipo, Integer total) {
        if (total > 0) {
            TipoEventoAgrType tipoEvento = new TipoEventoAgrType();
            tipoEvento.setTipoEvento(tipo.getDescription());
            tipoEvento.setNumeroDeEventos(String.valueOf(total));
            lista.add(tipoEvento);
        }
    }

    private void setDatosResumenRegistros(ResumenEventosType resumenEventos, List<RegistroVFDTO> listRegistros) throws BusinessException {

        logger.info("--- RESUMEN DE EVENTOS: Recopilando información de RegistrosVF para el resumen de eventos ---");

        Integer totalRegistrosAlta = 0;
        Integer totalRegistrosAnulacion = 0;
        Double totalImportesNetos = 0.0;
        Double totalImportesBrutos = 0.0;

        for (RegistroVFDTO registro : listRegistros) {

            if (registro.getFactura() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Registro sin datos de factura");
            }

            if (registro.getFactura().getTotNeto() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Factura sin total neto");
            }

            if (registro.getFactura().getTotPagar() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Facura sin total");
            }

            switch (registro.getTipo()) {
                case ALTA:
                    totalImportesNetos += registro.getFactura().getTotNeto();
                    totalImportesBrutos += registro.getFactura().getTotPagar();
                    totalRegistrosAlta++;
                    break;

                case ANULACION:
                    totalRegistrosAnulacion++;
                    break;
                default:
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Tipo de registro no válido");
            }
        }

        resumenEventos.setNumeroDeRegistrosFacturacionAltaGenerados(String.valueOf(totalRegistrosAlta));
        resumenEventos.setSumaCuotaTotalAlta(String.valueOf(totalImportesNetos));
        resumenEventos.setSumaImporteTotalAlta(String.valueOf(totalImportesBrutos));
        resumenEventos.setNumeroDeRegistrosFacturacionAnulacionGenerados(String.valueOf(totalRegistrosAnulacion));
    }

    private void crearResumenEventos(EmpresaBIDTO empresa, List<EventoVFDTO> listEventos, List<RegistroVFDTO> listRegistros)
            throws BusinessException, RuleException, ApiException, JAXBException, ParserConfigurationException, SAXException, IOException,
            XAdES4jException, TransformerException {

        EventoVFDTO eventoFilter = new EventoVFDTO();
        eventoFilter.setEmpresa(empresa);
        EventoVFDTO eventoAnterior = eventosVFBusiness.getLast(eventoFilter);

        if (eventoAnterior != null && !listEventos.contains(eventoAnterior)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El listado de eventos no contiene el evento anterior");
        }

        EventoVFDTO eventoResumen = new EventoVFDTO();
        eventoResumen.setFecha(new Date());
        eventoResumen.setEmpresa(empresa);
        eventoResumen.setProceso(null);
        eventoResumen.setTipo(EventoVFTipoEnum.RESUMEN_EVENTOS);

        RegistroEvento registroEvento = new RegistroEvento();
        registroEvento.setIDVersion(ID_VERSION);
        EventoType eventoType = new EventoType();
        registroEvento.setEvento(eventoType);

        eventoType.setSistemaInformatico(sistemaInformaticoBusiness.generar());
        eventoType.getSistemaInformatico().setIDOtro(new IDOtroType());
        eventoType.setFechaHoraHusoGenEvento(DateTimeFormat.format(new Date()));

        eventoType.setTipoEvento(EventoVFTipoEnum.RESUMEN_EVENTOS.getValueVerifactu());
        eventoType.setDatosPropiosEvento(crearDatosPropiosEvento(listEventos, listRegistros));

        eventoType.setObligadoEmision(generarDatosObligadoRemision(empresa));

        eventoType.setEncadenamiento(generarDatosEncadenamiento(eventoAnterior));

        eventoType.setTipoHuella(TIPO_HUELLA);
        eventoType.setHuellaEvento(GeneradorHuella.calcularHuellaEvento(registroEvento));

        eventoResumen.setXml(XMLUtils.convertDocumentToString(firmarXML(registroEvento)));

        if (eventoAnterior != null) {
            eventoResumen.setEventoAnterior(eventoAnterior);
        }

        eventosVFBusiness.create(eventoResumen);

        for (EventoVFDTO evento : listEventos) {
            if (evento.equals(eventoAnterior)) {
                evento.setEventoSiguiente(eventoResumen);
            }
            evento.setCodEventoResumen(eventoResumen.getId());
            eventosVFBusiness.modify(evento);
        }

        for (RegistroVFDTO registro : listRegistros) {
            registro.setCodEventoResumen(eventoResumen.getId());
            registrosVFBusiness.modify(registro);
        }
    }

    private DatosPropiosEventoType crearDatosPropiosEvento(List<EventoVFDTO> listEventos, List<RegistroVFDTO> listRegistros)
            throws BusinessException {
        ResumenEventosType resumenEventos = new ResumenEventosType();
        resumenEventos.getTipoEvento().addAll(setDatosResumenEventos(listEventos));
        setDatosResumenRegistros(resumenEventos, listRegistros);

        DatosPropiosEventoType datosPropiosEventoResumen = new DatosPropiosEventoType();
        datosPropiosEventoResumen.setResumenEventos(resumenEventos);

        return datosPropiosEventoResumen;
    }

    private PersonaFisicaJuridicaESType generarDatosObligadoRemision(EmpresaBIDTO empresa) {
        PersonaFisicaJuridicaESType obligadoiRemision = new PersonaFisicaJuridicaESType();
        obligadoiRemision.setNombreRazon(empresa.getName());
        obligadoiRemision.setNIF(empresa.getCif().replace("ES", ""));
        return obligadoiRemision;
    }

    private EncadenamientoType generarDatosEncadenamiento(EventoVFDTO eventoAnterior) throws JAXBException {
        EncadenamientoType encadenamientoType = new EncadenamientoType();
        RegEventoAntType regEventoAntType = new RegEventoAntType();

        if (eventoAnterior != null) {
            encadenamientoType.setPrimerEvento(SiNoType.N.value());

            RegistroEvento registroEventoAnterior = XMLUtils.convertStringToObject(eventoAnterior.getXml(), RegistroEvento.class);
            regEventoAntType.setTipoEvento(registroEventoAnterior.getEvento().getTipoEvento());
            regEventoAntType.setFechaHoraHusoGenEvento(registroEventoAnterior.getEvento().getFechaHoraHusoGenEvento());
            regEventoAntType.setHuellaEvento(registroEventoAnterior.getEvento().getHuellaEvento());

        } else {
            encadenamientoType.setPrimerEvento(SiNoType.S.value());
        }

        encadenamientoType.setEventoAnterior(regEventoAntType);
        return encadenamientoType;
    }

    private Document firmarXML(RegistroEvento registroEvento) throws JAXBException, ParserConfigurationException, SAXException, IOException,
            BusinessException, XAdES4jException, RuleException, ApiException {

        SettingVFDTO setting = settingsVFBusiness.recuperar();

        XadesEpesEnvelopedSigner xadesEpesEnvelopedSigner = new XadesEpesEnvelopedSigner(KeyStoreType.PKCS12, setting.getCertificadoRuta(),
                setting.getCertificadoPass(), SignaturePolicy.IDENTIFIER, SignaturePolicy.getDocumentStream(), SignaturePolicy.DOCUMENT_LOCATION_URL);

        return xadesEpesEnvelopedSigner.sign(XMLUtils.convertObjecToDocument(registroEvento));
    }

    /**
     * Verifica si es posible ejecutar el proceso atendiendo a las excepciones que existen en el sistema si resolver.
     * 
     * @return <code>true</code> ejecución bloqueada.<br>
     *         <code>false</code> ejecución no bloqueada.
     */
    private boolean ejecucionBloqueada(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
        ExcepcionVFDTO excepcionFilter = new ExcepcionVFDTO();

        excepcionFilter.setEmpresa(empresa);
        excepcionFilter.setResuelta(false);

        List<ExcepcionVFDTO> listExcepcion = excepcionesVFBusiness.find(excepcionFilter);

        for (ExcepcionVFDTO excepcionLoop : listExcepcion) {
            if (excepcionLoop.getTipo() == ExcepcionVFTipoEnum.DESCONOCIDA //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.TRAZABILIDAD //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.CERTIFICADO //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.ERROR_RESUMEN_EVENTOS) {
                return true;
            }
        }

        return false;
    }

    private void tratarException(Exception ex, EmpresaBIDTO empresa, ExcepcionVFTipoEnum tipo) {
        try {
            if (empresa == null) {
                logger.error(ex.getMessage(), ex);
            } else {
                // Convierte el stack trace a String
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);

                ex.printStackTrace(pw);

                ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

                excepcion.setEmpresa(empresa);
                excepcion.setTipo(tipo);
                excepcion.setDescripcion(ex.getMessage());
                excepcion.setDetalle(sw.toString());
                excepcion.setNotificarSoporte(true);

                excepcionesVFBusiness.persistir(excepcion);
            }
        } catch (Exception e) {
            logger.error(ex.getMessage(), ex);
            logger.error(e.getMessage(), e);
        }
    }

    private void notificarExcepciones() throws BusinessException {
        try {
            ExcepcionVFDTO filter = new ExcepcionVFDTO();
            filter.setResuelta(false);
            filter.setNotificarSoporte(true);
            filter.setTipo(ExcepcionVFTipoEnum.ERROR_RESUMEN_EVENTOS);

            List<ExcepcionVFDTO> lista = excepcionesVFBusiness.find(filter);

            if (lista == null || lista.isEmpty()) {
                logger.info("No hay excepciones para notificar.");
                return;
            }

            lista = filtrarExcepcionesParaNotificar(lista);

            logger.info("Se han encontrado {} excepciones para notificar.", lista.size());

            mailBusiness.configFromSystem();
            mailBusiness.sendMail(excepcionesVFBusiness.prepararEnvioEmail(lista));
            logger.info("Correo enviado");

            for (ExcepcionVFDTO e : lista) {
                e.setUltimaNotificacion(new Date());
                excepcionesVFBusiness.modify(e);
            }
            logger.info("Excepciones actualizadas.");

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private List<ExcepcionVFDTO> filtrarExcepcionesParaNotificar(List<ExcepcionVFDTO> listaOriginal) {

        return listaOriginal.stream() //
                .filter(e -> checkFechaUltimaNotificacion(e.getUltimaNotificacion())).toList();
    }

    private static boolean checkFechaUltimaNotificacion(Date ultimaNotificacion) {
        if (ultimaNotificacion == null) {
            return true;
        }

        Calendar fechaPlazoReenvioNotificacion = Calendar.getInstance();
        fechaPlazoReenvioNotificacion.add(Calendar.DAY_OF_YEAR, PLAZO_DIAS_REENVIO_NOTIFICACION);

        return ultimaNotificacion.before(fechaPlazoReenvioNotificacion.getTime());
    }
}
