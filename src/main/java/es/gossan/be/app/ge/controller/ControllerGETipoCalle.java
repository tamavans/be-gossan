package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.ITipoCalleCCBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.TipoCalleCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TIPOCALLE)
public class ControllerGETipoCalle extends BasicController<TipoCalleCCDTO, TipoCalleCCMapper, ITipoCalleCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGETipoCalle.class);

    @Override
    @Autowired
    public void setBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        super.setBusiness(tipoCalleCCBusiness);
    }

    @Override
    protected TipoCalleCCDTO getObjectFor(Long id) {
        return new TipoCalleCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
