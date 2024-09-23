package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.atributos.business.IGRPImpresionBusiness;
import es.gossan.kernel.app.cc.atributos.mapper.GRPImpresionMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_GRPIMPRESION)
public class ControllerCCGRPImpresion extends BasicController<GRPImpresionDTO, GRPImpresionMapper, IGRPImpresionBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCGRPImpresion.class);

    @Override
    @Autowired
    public void setBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        super.setBusiness(grpImpresionBusiness);
    }

    @Override
    protected GRPImpresionDTO getObjectFor(Long id) {
        return new GRPImpresionDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
