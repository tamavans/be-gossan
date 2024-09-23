package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.llamadas.business.ITipLlamadaRABusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.TipLlamadaRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_TIPLLAMADA)
public class ControllerRATipLlamada extends BasicController<TipLlamadaRADTO, TipLlamadaRAMapper, ITipLlamadaRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRATipLlamada.class);

    @Override
    @Autowired
    public void setBusiness(ITipLlamadaRABusiness tipLlamadaRABusiness) {
        super.setBusiness(tipLlamadaRABusiness);
    }

    @Override
    protected TipLlamadaRADTO getObjectFor(Long id) {
        return new TipLlamadaRADTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
