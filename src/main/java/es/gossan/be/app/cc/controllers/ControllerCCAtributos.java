package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.cc.atributos.business.IAtributosBusiness;
import es.gossan.kernel.app.cc.atributos.mapper.AtributosMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ATRIBUTOS)
public class ControllerCCAtributos extends BasicController<AtributosDTO, AtributosMapper, IAtributosBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCAtributos.class);

    @Override
    @Autowired
    public void setBusiness(IAtributosBusiness atributosBusiness) {
        super.setBusiness(atributosBusiness);
    }

    @Override
    protected AtributosDTO getObjectFor(Long id) {
        return new AtributosDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
