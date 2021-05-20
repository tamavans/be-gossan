package es.gossan.be.app.cc.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.atributos.business.IGRPImpresionBusiness;
import es.gossan.be.app.cc.atributos.mapper.GRPImpresionMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/grp-impresion")
public class ControllerCCGRPImpresion extends BasicController<GRPImpresionDTO, GRPImpresionMapper, IGRPImpresionBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCGRPImpresion.class);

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
