package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.IDireccionCCBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.DireccionCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_DIRECCION)
public class ControllerGEDireccion extends BasicController<DireccionCCDTO, DireccionCCMapper, IDireccionCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEDireccion.class);

    @Override
    @Autowired
    public void setBusiness(IDireccionCCBusiness direccionCCBusiness) {
        super.setBusiness(direccionCCBusiness);
    }

    @Override
    protected DireccionCCDTO getObjectFor(Long id) {
        return new DireccionCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerDireccionCliente/{codCliente}/{tipoDireccion}")
    public DireccionCCDTO obtenerDireccionCliente(@PathVariable Long codCliente, @PathVariable Long tipoDireccion) {
        try {
            return getBusiness().obtenerDireccionCliente(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
