package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.data.business.ITiposSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.TiposSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_TIPOS)
public class ControllerSPTipos extends BasicController<TiposSPDTO, TiposSPMapper, ITiposSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPTipos.class);

    @Override
    @Autowired
    public void setBusiness(ITiposSPBusiness tiposSPBusiness) {
        super.setBusiness(tiposSPBusiness);
    }

    @Override
    protected TiposSPDTO getObjectFor(Long id) {
        return new TiposSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
