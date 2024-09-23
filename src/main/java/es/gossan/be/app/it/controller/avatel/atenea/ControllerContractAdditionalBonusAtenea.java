package es.gossan.be.app.it.controller.avatel.atenea;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.avatel.atenea.ContractAdditionalBonusBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.it.atenea.ContractBonusAtenea;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/contract-additional-bonus")
public class ControllerContractAdditionalBonusAtenea {

    private Logger logger = LoggerFactory.getLogger(ControllerContractAdditionalBonusAtenea.class);

    @Autowired
    private ContractAdditionalBonusBusiness contractAdditionalBonusBusiness;

    @PostMapping("/")
    public void create(@RequestBody ContractBonusAtenea contractBonusAtenea) {
        try {
            contractAdditionalBonusBusiness.crontract(contractBonusAtenea.getCustomerId(), contractBonusAtenea.getSubscriberId(),
                    contractBonusAtenea.getSelectedBonus());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
