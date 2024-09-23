package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IZonaImpositivaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.ZonaImpositivaBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA)
public class ControllerBIZonaImpositiva extends BasicController<ZonaImpositivaBIDTO, ZonaImpositivaBIMapper, IZonaImpositivaBIBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerBIZonaImpositiva.class);

    @Autowired
    @Override
    protected void setBusiness(IZonaImpositivaBIBusiness zonaImpositivaBIBusiness) {
        super.setBusiness(zonaImpositivaBIBusiness);
    }

    @Override
    protected ZonaImpositivaBIDTO getObjectFor(Long id) {
        ZonaImpositivaBIDTO zona = new ZonaImpositivaBIDTO();
        zona.setId(id);
        return zona;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
