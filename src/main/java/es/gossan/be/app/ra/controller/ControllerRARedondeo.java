package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ra.tarificacion.RedondeoRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IRedondeoRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.RedondeoRAMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_REDONDEO)
public class ControllerRARedondeo extends BasicController<RedondeoRADTO, RedondeoRAMapper, IRedondeoRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRARedondeo.class);

    @Override
    @Autowired
    public void setBusiness(IRedondeoRABusiness redondeoRABusiness) {
        super.setBusiness(redondeoRABusiness);
    }

    @Override
    protected RedondeoRADTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/")
    public List<RedondeoRADTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public RedondeoRADTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

}
