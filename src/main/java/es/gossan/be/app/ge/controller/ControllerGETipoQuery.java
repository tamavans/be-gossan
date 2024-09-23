package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.query.TipoQueryGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.query.business.ITipoQueryGEBusiness;
import es.gossan.kernel.app.ge.query.mapper.TipoQueryGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TIPOQUERY)
public class ControllerGETipoQuery extends BasicController<TipoQueryGEDTO, TipoQueryGEMapper, ITipoQueryGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGETipoQuery.class);

    @Override
    @Autowired
    public void setBusiness(ITipoQueryGEBusiness tipoQueryGEBusiness) {
        super.setBusiness(tipoQueryGEBusiness);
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
