package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.llamadas.business.IDesFranHorAsocRABusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.DesFranHorAsocRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_DESFRANHORASOC)
public class ControllerRADesFranHorAsoc extends BasicController<DesFranHorAsocRADTO, DesFranHorAsocRAMapper, IDesFranHorAsocRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRADesFranHorAsoc.class);

    @Override
    @Autowired
    public void setBusiness(IDesFranHorAsocRABusiness desFranHorAsocRABusiness) {
        super.setBusiness(desFranHorAsocRABusiness);
    }

    @Override
    protected DesFranHorAsocRADTO getObjectFor(Long id) {
        return new DesFranHorAsocRADTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
