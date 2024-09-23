package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.ITipoDireccionCCBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.TipoDireccionCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TIPODIRECCION)
public class ControllerGETipoDireccion extends BasicController<TipoDireccionCCDTO, TipoDireccionCCMapper, ITipoDireccionCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGETipoDireccion.class);

    @Override
    @Autowired
    public void setBusiness(ITipoDireccionCCBusiness tipoDireccionCCBusiness) {
        super.setBusiness(tipoDireccionCCBusiness);
    }

    @Override
    protected TipoDireccionCCDTO getObjectFor(Long id) {
        return new TipoDireccionCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
