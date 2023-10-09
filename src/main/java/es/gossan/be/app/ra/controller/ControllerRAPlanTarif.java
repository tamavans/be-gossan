package es.gossan.be.app.ra.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.tarificacion.business.IPlanTarifRABusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.re.informes.PlanTarifExportDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_PLANTARIF)
public class ControllerRAPlanTarif {

    private Logger logger = Logger.getLogger(ControllerRAPlanTarif.class);

    @Autowired
    private IPlanTarifRABusiness planTarifRABusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<PlanTarifRADTO> obtenerTodos() {

        List<PlanTarifRADTO> list = null;
        try {
            list = planTarifRABusiness.findAll(null);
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

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public PlanTarifRADTO obtenerPorID(@PathVariable String id) {
        try {
            return planTarifRABusiness.findById(new PlanTarifRADTO(id));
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
    public List<PlanTarifRADTO> search(@RequestBody PlanTarifRADTO dto) {
        try {
            return planTarifRABusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/exportarPlanTarifarioCSV", method = RequestMethod.POST)
    public StreamDTO exportarPlanTarifarioCSV(@RequestBody PlanTarifRADTO dto) {
        try {
            return planTarifRABusiness.exportarPlanTarifarioCSV(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/exportarPlanTarifario", method = RequestMethod.POST)
    public List<PlanTarifExportDTO> exportarPlanTarifario(@RequestBody PlanTarifRADTO dto) {
        try {
            return planTarifRABusiness.exportarPlanTarifario(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
