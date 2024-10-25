package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IRangoComisionesMKBusiness;
import es.gossan.kernel.app.mk.mapper.RangoComisionesMKMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES)
public class ControllerMKRangoComisiones extends BasicController<RangoComisionesMKDTO, RangoComisionesMKMapper, IRangoComisionesMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKRangoComisiones.class);

    @Override
    @Autowired
    public void setBusiness(IRangoComisionesMKBusiness rangoComisionesMKBusiness) {
        super.setBusiness(rangoComisionesMKBusiness);
    }

    @Override
    protected RangoComisionesMKDTO getObjectFor(Long id) {
        RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
        rangoComisiones.setId(id);

        return rangoComisiones;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
