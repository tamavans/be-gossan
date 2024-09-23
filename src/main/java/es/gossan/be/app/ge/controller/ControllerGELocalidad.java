package es.gossan.be.app.ge.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ge.direccion.business.ILocalidadGEBusiness;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.mapper.LocalidadGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_LOCALIDAD)
public class ControllerGELocalidad extends BasicController<LocalidadGEDTO, LocalidadGEMapper, ILocalidadGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGELocalidad.class);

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

    @GetMapping(path = "/obtenerCombo/{name}")
    public List<LocalidadGEDTO> obtenerCombo(@PathVariable String name) {
        try {
            LocalidadGEDTO loc = new LocalidadGEDTO();
            loc.setName(name);
            return getBusiness().obtenerCombo(loc);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
