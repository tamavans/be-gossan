package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.controllers.ControllerCCTipoIdentificador;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.co.cobros.mapper.FormaPagoCOMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/forma-pago")
public class ControllerCOFormaPago extends BasicController<FormaPagoCODTO, FormaPagoCOMapper, IFormaPagoCOBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCTipoIdentificador.class);

    @Override
    @Autowired
    public void setBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        super.setBusiness(formaPagoCOBusiness);
    }

    @Override
    protected FormaPagoCODTO getObjectFor(Long id) {
        return new FormaPagoCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
