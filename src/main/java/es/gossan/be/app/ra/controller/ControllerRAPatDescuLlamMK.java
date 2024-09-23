package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IPatDescuLlamMKRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.PatDescuLlamMKRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK)
public class ControllerRAPatDescuLlamMK extends BasicController<PatDescuLlamMKRADTO, PatDescuLlamMKRAMapper, IPatDescuLlamMKRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAPatDescuLlamMK.class);

    @Autowired
    @Override
    protected void setBusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        super.setBusiness(patDescuLlamMKRABusiness);
    }

    @Override
    protected PatDescuLlamMKRADTO getObjectFor(Long id) {
        return new PatDescuLlamMKRADTO(id, null);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
