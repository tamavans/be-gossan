package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.EmpresaBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_EMPRESA)
public class ControllerBIEmpresa extends BasicController<EmpresaBIDTO, EmpresaBIMapper, IEmpresaBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIEmpresa.class);

    @Autowired
    @Override
    protected void setBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        super.setBusiness(empresaBIBusiness);
    }

    @Override
    protected EmpresaBIDTO getObjectFor(Long id) {
        return new EmpresaBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
