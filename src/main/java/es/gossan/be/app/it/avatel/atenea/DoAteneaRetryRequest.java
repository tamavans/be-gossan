package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.ResponseTransaction;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.it.avatel.atenea.ICreateAteneaFactory;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Component("doAteneaRetryRequest")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class)
public class DoAteneaRetryRequest implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 7523533896115909257L;

    @Autowired
    private ICreateAteneaFactory createAteneaFactory;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    public String retry(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException, ApiException {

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

            return transaction.getTransactionId();
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

}
