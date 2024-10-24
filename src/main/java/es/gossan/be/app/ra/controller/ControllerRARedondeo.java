package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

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
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<RedondeoRADTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public RedondeoRADTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public RedondeoRADTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}
