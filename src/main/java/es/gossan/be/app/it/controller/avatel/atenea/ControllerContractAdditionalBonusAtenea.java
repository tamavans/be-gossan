package es.gossan.be.app.it.controller.avatel.atenea;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.it.atenea.ContractBonusAtenea;
import es.gossan.kernel.app.it.avatel.atenea.IContractAdditionalBonusBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/contract-additional-bonus")
public class ControllerContractAdditionalBonusAtenea {

    private Logger logger = LoggerFactory.getLogger(ControllerContractAdditionalBonusAtenea.class);

    @Autowired
    private IContractAdditionalBonusBusiness contractAdditionalBonusBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping("/")
    public void create(@RequestBody ContractBonusAtenea contractBonusAtenea) {
        try {
            contractAdditionalBonusBusiness.crontract(contractBonusAtenea.getCustomerId(), contractBonusAtenea.getSubscriberId(),
                    contractBonusAtenea.getSelectedBonus());
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
