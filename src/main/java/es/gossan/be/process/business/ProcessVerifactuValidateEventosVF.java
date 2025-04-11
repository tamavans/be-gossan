package es.gossan.be.process.business;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.it.verifactu.EventoVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.FailedItemDTO;
import es.gossan.kernel.app.it.verifactu.business.IEventosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IVerificacionAnomaliasVFBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Component
@RequestScope
public class ProcessVerifactuValidateEventosVF extends ManagedAsyncProcess<EventoVFCriteriaDTO, EventoVFDTO, FailedItemDTO<EventoVFDTO>> {

    private final IEventosVFBusiness eventosVFBusiness;
    private final IVerificacionAnomaliasVFBusiness verificarAnomaliasVF;

    @Autowired
    ProcessVerifactuValidateEventosVF( //
            IContextApp contextApp, //
            IEventosVFBusiness eventosVFBusiness, //
            IVerificacionAnomaliasVFBusiness verificarAnomaliasVF //
    ) {
        super(ProcessVerifactuValidateEventosVF.class.getName() + "." + contextApp.getProfile().name());
        this.eventosVFBusiness = eventosVFBusiness;
        this.verificarAnomaliasVF = verificarAnomaliasVF;
    }

    @Override
    public void processItem(EventoVFDTO eventoVF) throws Exception {
        try {
            verificarAnomaliasVF.verificar(eventoVF);
        } catch (JAXBException | ParserConfigurationException | SAXException | IOException | XAdES4jException | TransformerException
                | BusinessException | RuleException | ApiException e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public List<EventoVFDTO> getItems(EventoVFCriteriaDTO filter) throws Exception {
        try {
            return eventosVFBusiness.find(filter);
        } catch (BusinessException | RuleException | ApiException e) {
            return Collections.emptyList();
        }
    }

    @Override
    public FailedItemDTO<EventoVFDTO> getFailedItem(EventoVFDTO eventoVF, Exception excepcion) {
        FailedItemDTO<EventoVFDTO> eventoVFFailedDTO = new FailedItemDTO<>();
        eventoVFFailedDTO.setObject(eventoVF);
        eventoVFFailedDTO.setException(excepcion.getMessage());
        return eventoVFFailedDTO;
    }
}
