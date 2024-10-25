package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPlanComisionesMKBusiness;
import es.gossan.kernel.app.mk.mapper.PlanComisionesMKMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES)
public class ControllerMKPlanComisiones extends BasicController<PlanComisionesMKDTO, PlanComisionesMKMapper, IPlanComisionesMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPlanComisiones.class);

    @Override
    @Autowired
    public void setBusiness(IPlanComisionesMKBusiness planComisionesMKBusiness) {
        super.setBusiness(planComisionesMKBusiness);
    }

    @Override
    protected PlanComisionesMKDTO getObjectFor(Long id) {
        PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
        planComisiones.setId(id);

        return planComisiones;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
