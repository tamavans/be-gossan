package es.gossan.be.app.ra.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.tarificacion.business.IAsigImportesRABusiness;
import es.gossan.be.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_ASIG_IMPORTES)
public class ControllerRAAsigImportes extends BasicController<AsigImportesRADTO, AsigImportesRAMapper, IAsigImportesRABusiness> {

    private static Logger logger = Logger.getLogger(ControllerRAAsigImportes.class);

    @Override
    @Autowired
    public void setBusiness(IAsigImportesRABusiness asigImportesRABusiness) {
        super.setBusiness(asigImportesRABusiness);
    }

    @Override
    protected AsigImportesRADTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping(path = "/findExportar")
    public List<AsigImportesRADTO> findExportar(@RequestBody AsigImportesRADTO dto) {
        try {
            return getBusiness().findExportar(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<AsigImportesRADTO> dtoList) {
        try {
            getBusiness().modifyAll(dtoList);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
