package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificadorCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.clientes.business.ITipoIdentificadorCCBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.TipoIdentificadorCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_TIPOIDENTIFICADOR)
public class ControllerCCTipoIdentificador extends BasicController<TipoIdentificadorCCDTO, TipoIdentificadorCCMapper, ITipoIdentificadorCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCTipoIdentificador.class);

    @Override
    @Autowired
    public void setBusiness(ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness) {
        super.setBusiness(tipoIdentificadorCCBusiness);
    }

    @Override
    protected TipoIdentificadorCCDTO getObjectFor(Long id) {
        return new TipoIdentificadorCCDTO(id, null);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
