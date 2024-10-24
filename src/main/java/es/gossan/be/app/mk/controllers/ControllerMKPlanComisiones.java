package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPlanComisionesMKBusiness;
import es.gossan.kernel.app.mk.mapper.PlanComisionesMKMapper;
import springfox.documentation.annotations.ApiIgnore;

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
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public PlanComisionesMKDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PlanComisionesMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "planComisiones/{id}")
    public PlanComisionesMKDTO obtenerPorPlanComisiones(@PathVariable Long id) {
        try {
            PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
            planComisiones.setId(id);
            return getBusiness().findById(planComisiones);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "planComisiones/{id}")
    public void deletePorPlanComisiones(@PathVariable Long id) {
        try {
            PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
            planComisiones.setId(id);
            getBusiness().delete(planComisiones);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
