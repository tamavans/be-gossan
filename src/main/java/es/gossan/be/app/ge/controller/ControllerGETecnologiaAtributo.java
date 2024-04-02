package es.gossan.be.app.ge.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.data.business.ITecnologiaAtributoGEBusiness;
import es.gossan.be.app.ge.data.mapper.TecnologiaAtributoGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ge.TecnologiaAtributoGEDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO)
public class ControllerGETecnologiaAtributo
        extends BasicController<TecnologiaAtributoGEDTO, TecnologiaAtributoGEMapper, ITecnologiaAtributoGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGETecnologiaAtributo.class);

    @Autowired
    @Override
    protected void setBusiness(ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness) {
        super.setBusiness(tecnologiaAtributoGEBusiness);
    }

    @Override
    protected TecnologiaAtributoGEDTO getObjectFor(Long id) {
        return new TecnologiaAtributoGEDTO(id, null); // delete by tecnología
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public TecnologiaAtributoGEDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
