package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.mk.business.IPlanComisionesMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/plan-comisiones")
public class ControllerMKPlanComisiones {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPlanComisiones.class);

    @Autowired
    private IPlanComisionesMKBusiness planComisionesMKBusiness;

    @GetMapping(path = "/")
    public List<PlanComisionesMKDTO> obtenerTodos() {

        List<PlanComisionesMKDTO> list = null;
        try {
            list = planComisionesMKBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/{codPlan}")
    public PlanComisionesMKDTO obtenerPorID(@PathVariable Long codPlan) {
        try {
            PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
            planComisiones.setId(codPlan);
            return planComisionesMKBusiness.findById(planComisiones);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<PlanComisionesMKDTO> search(@RequestBody PlanComisionesMKDTO dto) {
        try {
            return planComisionesMKBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public PlanComisionesMKDTO create(@RequestBody PlanComisionesMKDTO newParam) {
        try {
            return planComisionesMKBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public PlanComisionesMKDTO update(@RequestBody PlanComisionesMKDTO modifyParam) {
        try {
            return planComisionesMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codPlan}")
    public void delete(@PathVariable Long codPlan) {
        try {
            PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
            planComisiones.setId(codPlan);
            planComisionesMKBusiness.delete(planComisiones);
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
