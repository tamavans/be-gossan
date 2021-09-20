package es.gossan.be.app.it.avatel.atenea;

import java.net.SocketTimeoutException;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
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
import es.gossan.it.atenea.service.line.CreateLineService;

@Component("createSubscriberAteneaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CreateSubscriberAteneaBusinessImpl implements CreateSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1115790693625371939L;

    @Autowired
    private CreateAteneaFactory createAteneaFactory;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void create(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        AbonadosCCDTO createSubscriber = null;
        if (subscriber.getId() == null) {
            createSubscriber = abonadosCCBusiness.create(subscriber);
        } else {
            createSubscriber = prepareMigrateSubscriber(subscriber);
            abonadosCCBusiness.updateMigraManual(createSubscriber);
            abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(),
                    Constantes.Atributos.Telefonia.MOVIL_MIGRATED_OFFER_ID, subscriber.getPaquete().getId().toString()));
            if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
                StringBuilder serviceList = new StringBuilder();
                for (AbonadoServicioCCDTO item : subscriber.getServicios()) {
                    serviceList.append(",").append(item.getServicio().getId());
                }
                abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(),
                        Constantes.Atributos.Telefonia.MOVIL_MIGRATED_SERVICES_ID, serviceList.substring(1)));

            }
        }
        ResponseTransaction transaction = sendAteneaLine(service.get().createCreateLineService(), ateneaLine);

        updateTransactionInfo(createSubscriber, transaction);

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void fixSubscriber(AbonadosCCDTO subscriber, String orderId) throws RuleException, BusinessException {
        AbonadosCCDTO createSubscriber = prepareMigrateSubscriber(subscriber);
        abonadosCCBusiness.updateMigraManual(createSubscriber);
        abonadoAtributoCCBusiness
                .persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID, orderId));
        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.Atributos.Telefonia.MOVIL_MIGRATED_OFFER_ID,
                subscriber.getPaquete().getId().toString()));

        if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
            StringBuilder serviceList = new StringBuilder();
            for (AbonadoServicioCCDTO item : subscriber.getServicios()) {
                serviceList.append(",").append(item.getServicio().getId());
            }
            abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(),
                    Constantes.Atributos.Telefonia.MOVIL_MIGRATED_SERVICES_ID, serviceList.substring(1)));

        }
    }

    private AbonadosCCDTO prepareMigrateSubscriber(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AbonadosCCDTO prepareSubscriber = new AbonadosCCDTO(subscriber.getId());
        prepareSubscriber.setLockStatus(AbonadoLockStatus.MIGRATING.value());
        prepareSubscriber.setCodComercial(subscriber.getCodComercial());

        return prepareSubscriber;
    }

    private ResponseTransaction sendAteneaLine(CreateLineService ateneaCreateServiceLine, CreateSubscriberLine ateneaLine) throws RuleException {
        ResponseTransaction transaction = null;
        boolean obtenemosTimeout = false;
        try {
            if (ateneaLine instanceof CreateLine) {
                transaction = ateneaCreateServiceLine.create((CreateLine) ateneaLine);
            } else {
                transaction = ateneaCreateServiceLine.createAdditionalLine((CreateAdditionalLine) ateneaLine);
            }
        } catch (AteneaDataException e) {

            if (e.getCause() instanceof SocketTimeoutException) {
                obtenemosTimeout = true;
            } else {
                throw new RuleException(e.getMessage(), e);
            }

        }
        if (!obtenemosTimeout && (transaction == null || StringUtils.isBlank(transaction.getTransactionId()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_AVAILABLE));
        }
        return transaction;
    }

    private void updateTransactionInfo(AbonadosCCDTO subscriber, ResponseTransaction transaction) throws BusinessException, RuleException {

        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(subscriber.getId(), Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID,
                (transaction != null) ? transaction.getTransactionId() : null));

        if (subscriber.getSubscribersChild() != null && !subscriber.getSubscribersChild().isEmpty()) {
            for (AbonadosCCDTO child : subscriber.getSubscribersChild()) {
                child.addAttribute(Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID, (transaction != null) ? transaction.getTransactionId() : null);
                abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(child.getId(), Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID,
                        (transaction != null) ? transaction.getTransactionId() : null));
            }
        }
    }

}
