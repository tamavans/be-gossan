package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.data.business.IEstadosSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.EstadosSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_ESTADOS)
public class ControllerSPEstados extends BasicController<EstadosSPDTO, EstadosSPMapper, IEstadosSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPEstados.class);

    @Override
    @Autowired
    public void setBusiness(IEstadosSPBusiness estadosSPBusiness) {
        super.setBusiness(estadosSPBusiness);
    }

    @Override
    protected EstadosSPDTO getObjectFor(Long id) {
        return new EstadosSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
