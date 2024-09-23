package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.tarificacion.TipPlanTarifRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.ITipPlanTarifRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.TipPlanTarifRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_TIP_PLAN_TARIF)
public class ControllerRATipPlanTarif extends BasicController<TipPlanTarifRADTO, TipPlanTarifRAMapper, ITipPlanTarifRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRATipPlanTarif.class);

    @Override
    @Autowired
    public void setBusiness(ITipPlanTarifRABusiness tipPlanTarifRABusiness) {
        super.setBusiness(tipPlanTarifRABusiness);
    }

    @Override
    protected TipPlanTarifRADTO getObjectFor(Long id) {
        TipPlanTarifRADTO tipPlanTarif = new TipPlanTarifRADTO();
        tipPlanTarif.setTipPlanTarif(id.toString());
        return tipPlanTarif;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
