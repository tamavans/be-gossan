package es.gossan.be.app.sp.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.data.business.IAsignacionesSPBusiness;
import es.gossan.be.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.controller.ControllerGSParam;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/sp/asignacion")
public class ControllerSPAsignaciones extends BasicController<AsignacionesSPDTO, AsignacionesSPMapper, IAsignacionesSPBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGSParam.class);

    @Override
    @Autowired
    public void setBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        super.setBusiness(asignacionesSPBusiness);
    }

    @Override
    protected AsignacionesSPDTO getObjectFor(Long id) {
        return new AsignacionesSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/getComboManager", method = RequestMethod.GET)
    public List<AsignacionesSPDTO> getComboManager() {
        try {
            return getBusiness().getComboManager(new AsignacionesSPDTO());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/getComboManager/{id}", method = RequestMethod.GET)
    public List<AsignacionesSPDTO> getComboManager(@PathVariable Long id) {
        try {
            return getBusiness().getComboManager(new AsignacionesSPDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
