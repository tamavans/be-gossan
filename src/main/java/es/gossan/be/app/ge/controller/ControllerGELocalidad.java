package es.gossan.be.app.ge.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.direccion.business.ILocalidadGEBusiness;
import es.gossan.be.app.ge.direccion.mapper.LocalidadGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ge/direccion/localidad")
public class ControllerGELocalidad extends BasicController<LocalidadGEDTO, LocalidadGEMapper, ILocalidadGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGELocalidad.class);

    @Override
    @Autowired
    public void setBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        super.setBusiness(localidadGEBusiness);
    }

    @Override
    protected LocalidadGEDTO getObjectFor(Long id) {
        return new LocalidadGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/obtenerCombo/{name}", method = RequestMethod.GET)
    public List<LocalidadGEDTO> obtenerCombo(@PathVariable String name) {
        try {
            LocalidadGEDTO loc = new LocalidadGEDTO();
            loc.setName(name);
            return getBusiness().obtenerCombo(loc);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }
}
