package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.tarificacion.TipValorMKRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.ITipValorMKRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.TipValorMKRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_TIPVALOR)
public class ControllerRATipValorMK extends BasicController<TipValorMKRADTO, TipValorMKRAMapper, ITipValorMKRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRATipValorMK.class);

    @Override
    @Autowired
    public void setBusiness(ITipValorMKRABusiness tipValorMKRABusiness) {
        super.setBusiness(tipValorMKRABusiness);
    }

    @Override
    protected TipValorMKRADTO getObjectFor(Long id) {
        return new TipValorMKRADTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
