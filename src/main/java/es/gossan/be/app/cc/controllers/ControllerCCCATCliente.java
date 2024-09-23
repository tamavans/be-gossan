package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.kernel.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CATCLIENTE)
public class ControllerCCCATCliente extends BasicController<CATClienteDTO, CATClienteMapper, ICATClienteBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCCATCliente.class);

    @Override
    @Autowired
    public void setBusiness(ICATClienteBusiness catClienteBusiness) {
        super.setBusiness(catClienteBusiness);
    }

    @Override
    protected CATClienteDTO getObjectFor(Long id) {
        return new CATClienteDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerCatCliente/{codCliente}")
    public CATClienteDTO obtenerCatCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerCatCliente(new CATClienteDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerCatClientePorNumFactInterno/{numFactInterno}")
    public CATClienteDTO obtenerCatClientePorNumFactInterno(@PathVariable Long numFactInterno) {
        try {
            return getBusiness().obtenerCatClientePorNumFactInterno(numFactInterno);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
