package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPlanComisionesMKBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/plan-comisiones")
public class ControllerMKPlanComisiones {

    private static Logger logger = Logger.getLogger(ControllerMKPlanComisiones.class);

    @Autowired
    private IPlanComisionesMKBusiness planComisionesMKBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<PlanComisionesMKDTO> obtenerTodos() {

        List<PlanComisionesMKDTO> list = null;
        try {
            list = planComisionesMKBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/{codPlan}", method = RequestMethod.GET)
    public PlanComisionesMKDTO obtenerPorID(@PathVariable Long codPlan) {
        try {
            PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
            planComisiones.setId(codPlan);
            return planComisionesMKBusiness.findById(planComisiones);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<PlanComisionesMKDTO> search(@RequestBody PlanComisionesMKDTO dto) {
        try {
            return planComisionesMKBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public PlanComisionesMKDTO create(@RequestBody PlanComisionesMKDTO newParam) {
        try {
            return planComisionesMKBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public PlanComisionesMKDTO update(@RequestBody PlanComisionesMKDTO modifyParam) {
        try {
            return planComisionesMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codPlan}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codPlan) {
        try {
            PlanComisionesMKDTO planComisiones = new PlanComisionesMKDTO();
            planComisiones.setId(codPlan);
            planComisionesMKBusiness.delete(planComisiones);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
