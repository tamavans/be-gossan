package es.gossan.be.app.ge.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.IPaisGEBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.PaisGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_PAIS)
public class ControllerGEPais extends BasicController<PaisGEDTO, PaisGEMapper, IPaisGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEPais.class);

    @Override
    @Autowired
    public void setBusiness(IPaisGEBusiness paisGEBusiness) {
        super.setBusiness(paisGEBusiness);
    }

    @Override
    protected PaisGEDTO getObjectFor(Long id) {
        return new PaisGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/paisDefault")
    public List<PaisGEDTO> obtenerPaisDefault(@PathVariable String name) {
        try {
            return getBusiness().obtenerPaisDefault();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
