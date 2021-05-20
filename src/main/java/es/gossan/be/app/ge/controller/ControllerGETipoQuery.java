package es.gossan.be.app.ge.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.query.business.ITipoQueryGEBusiness;
import es.gossan.be.app.ge.query.mapper.TipoQueryGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.query.TipoQueryGEDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ge/tipo-query")
public class ControllerGETipoQuery extends BasicController<TipoQueryGEDTO, TipoQueryGEMapper, ITipoQueryGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGETipoQuery.class);

    @Override
    @Autowired
    public void setBusiness(ITipoQueryGEBusiness TipoQueryGEBusiness) {
        super.setBusiness(TipoQueryGEBusiness);
    }

    @Override
    protected TipoQueryGEDTO getObjectFor(Long id) {
        return new TipoQueryGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
