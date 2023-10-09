package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IClienteFacturasCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS)
public class ControllerCCClienteFacturas {

    private static Logger logger = Logger.getLogger(ControllerCCClienteFacturas.class);

    @Autowired
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<ClienteFacturasCCDTO> obtenerTodos() {

        List<ClienteFacturasCCDTO> list = null;
        try {
            list = clienteFacturasCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/{codCliente}/{contador}", method = RequestMethod.GET)
    public ClienteFacturasCCDTO obtenerPorID(@PathVariable Long codCliente, @PathVariable Integer contador) {
        try {
            return clienteFacturasCCBusiness.findById(new ClienteFacturasCCDTO(codCliente, contador, null));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<ClienteFacturasCCDTO> search(@RequestBody ClienteFacturasCCDTO dto) {
        try {
            return clienteFacturasCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public ClienteFacturasCCDTO create(@RequestBody ClienteFacturasCCDTO newParam) {
        try {
            return clienteFacturasCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public ClienteFacturasCCDTO update(@RequestBody ClienteFacturasCCDTO modifyParam) {

        try {
            return clienteFacturasCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codCliente}/{contador}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codCliente, @PathVariable Integer contador) {
        try {
            ClienteFacturasCCDTO toDel = clienteFacturasCCBusiness.findById(new ClienteFacturasCCDTO(codCliente, contador, null));
            if (toDel != null)
                clienteFacturasCCBusiness.delete(toDel);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
    //
    // @RequestMapping(path = "/validarDelete/{codCliente}/{contador}", method = RequestMethod.GET)
    // public List<String> validarDelete(@PathVariable Long codCliente, @PathVariable Integer contador) {
    // try {
    // return clienteFacturasCCBusiness.validarDelete(new ClienteFacturasCCDTO(codCliente, contador, null));
    // } catch (BusinessException e) {
    // logger.error(e.getMessage(), e);
    // throw new InternalErrorException();
    // }
    // }

}
