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

import es.gossan.be.app.mk.business.IGRPServicioBIBusiness;
import es.gossan.be.app.mk.mapper.GRPServicioBIMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/grp-servicio")
public class ControllerMKGRPServicio extends BasicController<GRPServicioBIDTO, GRPServicioBIMapper, IGRPServicioBIBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerMKGRPServicio.class);

    @Override
    @Autowired
    public void setBusiness(IGRPServicioBIBusiness grpServicioBIBusiness) {
        super.setBusiness(grpServicioBIBusiness);
    }

    @Override
    protected GRPServicioBIDTO getObjectFor(Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public GRPServicioBIDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<GRPServicioBIDTO> search(@RequestBody GRPServicioBIDTO dto) {
        throw new ServiceUnavailableException();
    }

    @Override
    @RequestMapping(path = "/", method = RequestMethod.POST)
    public GRPServicioBIDTO create(@RequestBody GRPServicioBIDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @Override
    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public GRPServicioBIDTO update(@RequestBody GRPServicioBIDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

}
