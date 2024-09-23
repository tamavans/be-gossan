package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.data.business.ITipoImpresionGEBusiness;
import es.gossan.kernel.app.ge.data.mapper.TipoImpresionGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TIPOIMPRESION)
public class ControllerGETipoImpresion extends BasicController<TipoImpresionGEDTO, TipoImpresionGEMapper, ITipoImpresionGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGETipoImpresion.class);

    @Override
    @Autowired
    public void setBusiness(ITipoImpresionGEBusiness tipoImpresionGEBusiness) {
        super.setBusiness(tipoImpresionGEBusiness);
    }

    @Override
    protected TipoImpresionGEDTO getObjectFor(Long id) {
        return new TipoImpresionGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
