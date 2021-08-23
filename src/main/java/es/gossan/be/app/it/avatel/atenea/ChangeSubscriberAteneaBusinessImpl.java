package es.gossan.be.app.it.avatel.atenea;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.CambiaAbonadosCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.ChangeCustomerLineService;

@Component("changeSubscriberAteneaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ChangeSubscriberAteneaBusinessImpl implements ChangeSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -9087531114544966915L;

    @Autowired
    private CreateAteneaFactory createAteneaFactory;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private CambiaAbonadosCCBusiness cambiaAbonadosCCBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private transient IUtilsMessages utilsMessages;

    public void changeCustomer(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        cambiaAbonadosCCBusiness.cambiarAbonoCliente(subscriber);

        changeAteneaSubscriber(subscriber);
    }

    private void changeAteneaSubscriber(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        AbonadosCCDTO origenSubscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> serviceFactory = createAteneaFactory
                .getInstance(abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId())));

        if (!serviceFactory.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        try {
            ChangeCustomerLineService changeCustomerService = serviceFactory.get().createChangeCustomerLineService();
            ClienteCCDTO destinoCustomer = clienteCCBusiness.findById(new ClienteCCDTO(subscriber.getCliente().getId()));
            ClienteCCDTO origenCustomer = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(origenSubscriber.getCliente().getId()));

            if (origenSubscriber.getCodProvision() != null && origenSubscriber.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                ateneaChangeSubmit(changeCustomerService, destinoCustomer, origenCustomer, origenSubscriber);
            } else {
                List<AbonadosCCDTO> listChilds = abonadosCCBusiness.getChilds(new AbonadosCCDTO(origenSubscriber.getId()));
                for (AbonadosCCDTO item : listChilds) {
                    if (item.getCodProvision() != null && item.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                        ateneaChangeSubmit(changeCustomerService, destinoCustomer, origenCustomer, item);
                    }
                }
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    private void ateneaChangeSubmit(ChangeCustomerLineService changeCustomerService, ClienteCCDTO destinoCustomer, ClienteCCDTO origenCustomer,
            AbonadosCCDTO origenSubscriber) throws RuleException, AteneaDataException {
        if (noTienenMismoDominio(origenCustomer, destinoCustomer)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_CAMBIO_CLIENTE_DIFERENTES_DOMINIOS));
        } else {
            changeCustomerService.update(GetUpdateCustomerRequest.from.customer(destinoCustomer, origenSubscriber));
        }
    }

    private boolean noTienenMismoDominio(ClienteCCDTO origen, ClienteCCDTO destino) {
        return origen.getDomain() == null && destino.getDomain() != null
                || origen.getDomain() != null && !origen.getDomain().equals(destino.getDomain());
    }

}
