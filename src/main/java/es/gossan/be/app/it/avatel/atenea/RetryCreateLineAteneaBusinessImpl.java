package es.gossan.be.app.it.avatel.atenea;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.ResponseTransaction;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;

@Component("retryCreateLineAteneaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RetryCreateLineAteneaBusinessImpl implements RetryCreateLineAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1115790693625371939L;

    @Autowired
    private CreateAteneaFactory createAteneaFactory;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    public void retry(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        try {
            ResponseTransaction transaction = null;

            if (ateneaLine instanceof CreateLine) {
                transaction = service.get().createCreateLineService().create((CreateLine) ateneaLine);
            } else {
                transaction = service.get().createCreateLineService().createAdditionalLine((CreateAdditionalLine) ateneaLine);
            }

            abonadoAtributoCCBusiness.persistir(
                    new AbonadoAtributoCCDTO(subscriber.getId(), Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID, transaction.getTransactionId()));
            if (subscriber.getSubscribersChild() != null) {
                for (AbonadosCCDTO child : subscriber.getSubscribersChild()) {
                    abonadoAtributoCCBusiness.persistir(
                            new AbonadoAtributoCCDTO(child.getId(), Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID, transaction.getTransactionId()));
                }
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
            // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", e.getMessage()));
        }
    }

}
