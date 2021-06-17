package es.gossan.be.app.it.avatel.atenea;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.ResponseTransaction;
import es.gossan.it.atenea.model.line.update.UpdateLine;

@Component("updateSubscriberAteneaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class UpdateSubscriberAteneaBusinessImpl implements UpdateSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2946419067852679550L;

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private CreateAteneaFactory createAteneaFactory;
    @Autowired
    private RetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness;
    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @Override
    public void update(AbonadosCCDTO subscriber, UpdateLine updatePackageAtenea) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        List<AbonadoAtributoCCDTO> attr = abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId())));
        if (attr != null) {
            Set<Long> selectedIdAttr = subscriber.getAttributeMap().keySet();
            subscriber.setAtributosEliminar(new ArrayList<AbonadoAtributoCCDTO>());
            for (AbonadoAtributoCCDTO item : attr) {
                if (!selectedIdAttr.contains(item.getAtributo().getId())) {
                    subscriber.getAtributosEliminar().add(item);
                }
            }
        }
        abonadosCCBusiness.modify(subscriber);

        if (subscriber.getFecInstalacion() != null) {
            try {
                ResponseTransaction transaction = service.get().createUpdateLineService().update(updatePackageAtenea);

                if (transaction == null || StringUtils.isBlank(transaction.getTransactionId())) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_AVAILABLE));
                }
            } catch (AteneaDataException e) {
                throw new RuleException(e.getMessage(), e);
            }
        } else {
            retryCreateLineAteneaBusiness.send(subscriber.getCliente().getId(), subscriber.getId());
        }
    }

}
