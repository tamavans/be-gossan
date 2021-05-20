package es.gossan.be.app.cc.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.be.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CATCLIENTE)
public class ControllerCCCATCliente extends BasicController<CATClienteDTO, CATClienteMapper, ICATClienteBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCCATCliente.class);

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

    @RequestMapping(path = "/obtenerCatCliente/{codCliente}", method = RequestMethod.GET)
    public CATClienteDTO obtenerCatCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerCatCliente(new CATClienteDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerCatClientePorNumFactInterno/{numFactInterno}", method = RequestMethod.GET)
    public CATClienteDTO obtenerCatClientePorNumFactInterno(@PathVariable Long numFactInterno) {
        try {
            return getBusiness().obtenerCatClientePorNumFactInterno(numFactInterno);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
