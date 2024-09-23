package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.NumSerieBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_NUM_SERIE)
public class ControllerBINumSerie extends BasicController<NumSerieBIDTO, NumSerieBIMapper, INumSerieBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBINumSerie.class);

    @Override
    @Autowired
    public void setBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        super.setBusiness(numSerieBIBusiness);
    }

    @Override
    protected NumSerieBIDTO getObjectFor(Long id) {
        return new NumSerieBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
