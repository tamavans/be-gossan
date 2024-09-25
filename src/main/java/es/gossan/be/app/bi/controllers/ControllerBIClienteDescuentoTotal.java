package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.ClienteDescuentoTotalBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IClienteDescuentoTotalBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.ClienteDescuentoTotalBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CLIENTEDESCUENTOTOTAL)
public class ControllerBIClienteDescuentoTotal
        extends BasicController<ClienteDescuentoTotalBIDTO, ClienteDescuentoTotalBIMapper, IClienteDescuentoTotalBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIClienteDescuentoTotal.class);

    @Override
    @Autowired
    public void setBusiness(IClienteDescuentoTotalBIBusiness clienteDescuentoTotalBIBusiness) {
        super.setBusiness(clienteDescuentoTotalBIBusiness);
    }

    @Override
    protected ClienteDescuentoTotalBIDTO getObjectFor(Long id) {
        return new ClienteDescuentoTotalBIDTO().addId(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
