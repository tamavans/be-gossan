package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.sp.data.business.IAsignacionesSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_ASIGNACIONES)
public class ControllerSPAsignaciones extends BasicController<AsignacionesSPDTO, AsignacionesSPMapper, IAsignacionesSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPAsignaciones.class);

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

    @GetMapping(path = "/getComboManager")
    public List<AsignacionesSPDTO> getComboManager() {
        try {
            return getBusiness().getComboManager(new AsignacionesSPDTO());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/getComboManager/{id}")
    public List<AsignacionesSPDTO> getComboManager(@PathVariable Long id) {
        try {
            return getBusiness().getComboManager(new AsignacionesSPDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
