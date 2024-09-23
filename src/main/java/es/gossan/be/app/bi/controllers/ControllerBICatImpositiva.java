package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.ICatImpositivaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.CatImpositivaBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA)
public class ControllerBICatImpositiva extends BasicController<CatImpositivaBIDTO, CatImpositivaBIMapper, ICatImpositivaBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBICatImpositiva.class);

    @Override
    @Autowired
    public void setBusiness(ICatImpositivaBIBusiness catImpositivaBIBusiness) {
        super.setBusiness(catImpositivaBIBusiness);
    }

    @Override
    protected CatImpositivaBIDTO getObjectFor(Long id) {
        return new CatImpositivaBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
