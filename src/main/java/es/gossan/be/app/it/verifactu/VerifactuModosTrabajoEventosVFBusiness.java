package es.gossan.be.app.it.verifactu;

import java.io.IOException;
import java.util.Collections;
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
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFDTO;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFEnum;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner.KeyStoreType;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.SignaturePolicy;
import es.gossan.it.aeat.verifactu.eventossif.EncadenamientoType;
import es.gossan.it.aeat.verifactu.eventossif.EventoType;
import es.gossan.it.aeat.verifactu.eventossif.IDOtroType;
import es.gossan.it.aeat.verifactu.eventossif.PersonaFisicaJuridicaESType;
import es.gossan.it.aeat.verifactu.eventossif.RegEventoAntType;
import es.gossan.it.aeat.verifactu.eventossif.RegistroEvento;
import es.gossan.it.aeat.verifactu.eventossif.SiNoType;
import es.gossan.it.aeat.verifactu.eventossif.SistemaInformaticoType;
import es.gossan.it.aeat.verifactu.format.DateTimeFormat;
import es.gossan.kernel.app.it.verifactu.business.IEventosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IModosTrabajoVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISistemaInformaticoBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VerifactuModosTrabajoEventosVFBusiness implements IVerifactuModosTrabajoEventosVFBusiness {

    private static final Logger logger = LoggerFactory.getLogger(VerifactuModosTrabajoEventosVFBusiness.class);

    private static final String ID_VERSION = "1.0"; // Lista L15E de Verifactu, buscar y reemplazar cuando cambie
    private static final String TIPO_HUELLA = "SHA256"; // Lista L12E de Verifactu

    private final IEventosVFBusiness eventosVFBusiness;
    private final ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness;
    private final ISettingsVFBusiness settingsVFBusiness;
    private final IModosTrabajoVFBusiness modosTrabajoVFBusiness;

    @Autowired
    public VerifactuModosTrabajoEventosVFBusiness(//
            IEventosVFBusiness eventosVFBusiness, //
            ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness, //
            ISettingsVFBusiness settingsVFBusiness, //
            IModosTrabajoVFBusiness modosTrabajoVFBusiness //
    ) {
        this.eventosVFBusiness = eventosVFBusiness;
        this.sistemaInformaticoBusiness = sistemaInformaticoBusiness;
        this.settingsVFBusiness = settingsVFBusiness;
        this.modosTrabajoVFBusiness = modosTrabajoVFBusiness;
    }

    @Override
    public void crearEvento(EmpresaBIDTO empresa) throws BusinessException {
        try {
            ModoTrabajoVFDTO criteria = new ModoTrabajoVFDTO();
            criteria.setEmpresa(empresa);

            List<ModoTrabajoVFDTO> lista = modosTrabajoVFBusiness.find(criteria);

            if (lista == null || lista.isEmpty()) {
                logger.info("No hay modos de trabajo registrados en el sistema para la empresa {}", empresa);
                return;
            }

            // Ordenamos por id ascendente
            lista.sort((o1, o2) -> o1.getId().compareTo(o2.getId()));

            // Nos quedamos con los modo de trabajo a procesar
            lista = filtrarModosTrabajo(lista);

            for (ModoTrabajoVFDTO modotrabajoVF : lista) {

                EventoVFTipoEnum eventoVFTipoEnum;

                if (esPrimerRegistro(modotrabajoVF)) {
                    switch (modotrabajoVF.getModoTrabajo()) {
                        case NO_VERIFACTU:
                            eventoVFTipoEnum = EventoVFTipoEnum.INICIO_FUNCIONAMIENTO_NO_VERIFACTU;
                            break;
                        case VERIFACTU:
                            continue;
                        default:
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                    String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO_PARA_X, modotrabajoVF.getModoTrabajo(),
                                            ModoTrabajoVFEnum.class));
                    }
                } else {
                    switch (modotrabajoVF.getModoTrabajo()) {
                        case NO_VERIFACTU:
                            eventoVFTipoEnum = EventoVFTipoEnum.INICIO_FUNCIONAMIENTO_NO_VERIFACTU;
                            break;
                        case VERIFACTU:
                            eventoVFTipoEnum = EventoVFTipoEnum.FIN_FUNCIONAMIENTO_NO_VERIFACTU;
                            break;
                        default:
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                    String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO_PARA_X, modotrabajoVF.getModoTrabajo(),
                                            ModoTrabajoVFEnum.class));
                    }
                }

                EventoVFDTO evento = crearEventoModoTrabajo(empresa, eventoVFTipoEnum);
                modotrabajoVF.setCodEvento(evento.getId());
                modosTrabajoVFBusiness.modify(modotrabajoVF);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Devuelve los modos de trabajo no asociados a eventos y ya finalizados.
     */
    private List<ModoTrabajoVFDTO> filtrarModosTrabajo(List<ModoTrabajoVFDTO> listaOriginal) {
        if (listaOriginal == null)
            return Collections.emptyList();

        return listaOriginal.stream() //
                .filter(e -> e.getCodEvento() == null) //
                .filter(e -> e.getFecDesde().before(new Date())) //
                .toList();
    }

    private boolean esPrimerRegistro(ModoTrabajoVFDTO modotrabajoVF) throws BusinessException, RuleException, ApiException {
        ModoTrabajoVFDTO primerRegistro = modosTrabajoVFBusiness.getFirst(modotrabajoVF);
        return primerRegistro != null && primerRegistro.getId().equals(modotrabajoVF.getId());
    }

    private EventoVFDTO crearEventoModoTrabajo(EmpresaBIDTO empresa, EventoVFTipoEnum tipoEvento) throws BusinessException, RuleException,
            ApiException, JAXBException, ParserConfigurationException, SAXException, IOException, XAdES4jException, TransformerException {

        EventoVFDTO eventoFilter = new EventoVFDTO();
        eventoFilter.setEmpresa(empresa);
        EventoVFDTO eventoAnterior = eventosVFBusiness.getLast(eventoFilter);

        EventoVFDTO eventoModoTrabajo = new EventoVFDTO();
        eventoModoTrabajo.setFecha(new Date());
        eventoModoTrabajo.setEmpresa(empresa);
        eventoModoTrabajo.setProceso(null);
        eventoModoTrabajo.setTipo(tipoEvento);

        RegistroEvento registroEvento = new RegistroEvento();
        registroEvento.setIDVersion(ID_VERSION);
        EventoType eventoType = new EventoType();
        registroEvento.setEvento(eventoType);

        eventoType.setSistemaInformatico(sistemaInformaticoBusiness.generar());
        eventoType.getSistemaInformatico().setIDOtro(new IDOtroType());
        eventoType.setFechaHoraHusoGenEvento(DateTimeFormat.format(new Date()));

        eventoType.setTipoEvento(tipoEvento.getValueVerifactu());

        eventoType.setObligadoEmision(generarDatosObligadoRemision(empresa));

        eventoType.setEncadenamiento(generarDatosEncadenamiento(eventoAnterior));

        eventoType.setTipoHuella(TIPO_HUELLA);
        eventoType.setHuellaEvento(GeneradorHuella.calcularHuellaEvento(registroEvento));

        eventoModoTrabajo.setXml(XMLUtils.convertDocumentToString(firmarXML(registroEvento)));

        if (eventoAnterior != null) {
            eventoModoTrabajo.setEventoAnterior(eventoAnterior);
        }

        eventosVFBusiness.create(eventoModoTrabajo);

        if (eventoAnterior != null) {
            eventoAnterior.setEventoSiguiente(eventoModoTrabajo);
            eventosVFBusiness.modify(eventoAnterior);
        }

        return eventoModoTrabajo;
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

        XadesEpesEnvelopedSigner xadesEpesEnvelopedSigner = new XadesEpesEnvelopedSigner(KeyStoreType.PKCS12,
                settingsVFBusiness.getCertificadoRuta(setting).toString(), setting.getCertificadoPass(), SignaturePolicy.IDENTIFIER,
                SignaturePolicy.getDocumentStream(), SignaturePolicy.DOCUMENT_LOCATION_URL);

        return xadesEpesEnvelopedSigner.sign(XMLUtils.convertObjecToDocument(registroEvento));
    }
}
