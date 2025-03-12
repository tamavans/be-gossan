package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.FormasPagoCOMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_FORMAPAGO)
public class ControllerCOFormaPago extends BasicController<FormaPagoCODTO, FormasPagoCOMapper, IFormasPagoCOBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOFormaPago.class);

    @Override
    @Autowired
    public void setBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        super.setBusiness(formasPagoCOBusiness);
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
