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

import es.gossan.common.dto.app.it.verifactu.FailedItemDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IVerificacionAnomaliasVFBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Component
@RequestScope
public class ProcessVerifactuValidateRegistrosVF extends ManagedAsyncProcess<RegistroVFCriteriaDTO, RegistroVFDTO, FailedItemDTO<RegistroVFDTO>> {

    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IVerificacionAnomaliasVFBusiness verificarAnomaliasVF;

    @Autowired
    ProcessVerifactuValidateRegistrosVF( //
            IContextApp contextApp, //
            IRegistrosVFBusiness registrosVFBusiness, //
            IVerificacionAnomaliasVFBusiness verificarAnomaliasVF //
    ) {
        super(ProcessVerifactuValidateRegistrosVF.class.getName() + "." + contextApp.getProfile().name());
        this.registrosVFBusiness = registrosVFBusiness;
        this.verificarAnomaliasVF = verificarAnomaliasVF;
    }

    @Override
    public void processItem(RegistroVFDTO registroVF) throws Exception {
        try {
            verificarAnomaliasVF.verificar(registroVF);
        } catch (JAXBException | ParserConfigurationException | SAXException | IOException | XAdES4jException | TransformerException
                | BusinessException | RuleException | ApiException e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public List<RegistroVFDTO> getItems(RegistroVFCriteriaDTO filter) throws Exception {
        try {
            return registrosVFBusiness.find(filter);
        } catch (BusinessException | RuleException | ApiException e) {
            return Collections.emptyList();
        }
    }

    @Override
    public FailedItemDTO<RegistroVFDTO> getFailedItem(RegistroVFDTO registroVF, Exception excepcion) {
        FailedItemDTO<RegistroVFDTO> registroVFFailedDTO = new FailedItemDTO<>();
        registroVFFailedDTO.setObject(registroVF);
        registroVFFailedDTO.setException(excepcion.getMessage());
        return registroVFFailedDTO;
    }
}
