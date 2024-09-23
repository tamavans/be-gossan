package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.ICiclosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.CiclosBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CICLOS)
public class ControllerBICiclos extends BasicController<CiclosBIDTO, CiclosBIMapper, ICiclosBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBICiclos.class);

    @Override
    @Autowired
    public void setBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        super.setBusiness(ciclosBIBusiness);
    }

    @Override
    protected CiclosBIDTO getObjectFor(Long id) {
        return new CiclosBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
