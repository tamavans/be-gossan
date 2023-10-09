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

import es.gossan.be.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO)
public class ControllerCCClienteAtributo {

    private static final Logger logger = Logger.getLogger(ControllerCCClienteAtributo.class);

    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<ClienteAtributoCCDTO> obtenerTodos() {

        List<ClienteAtributoCCDTO> list = null;
        try {
            list = clienteAtributoCCBusiness.findAll(null);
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

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<ClienteAtributoCCDTO> search(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return clienteAtributoCCBusiness.find(dto);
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
    public ClienteAtributoCCDTO create(@RequestBody ClienteAtributoCCDTO newParam) {
        try {
            return clienteAtributoCCBusiness.create(newParam);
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
    public ClienteAtributoCCDTO update(@RequestBody ClienteAtributoCCDTO modifyParam) {

        try {
            return clienteAtributoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codCliente}/{codAtributo}", method = RequestMethod.GET)
    public ClienteAtributoCCDTO obtenerPorID(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            return clienteAtributoCCBusiness.findById(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codCliente}/{codAtributo}/{codSec}", method = RequestMethod.GET)
    public ClienteAtributoCCDTO obtenerPorIDSec(@PathVariable Long codCliente, @PathVariable Long codAtributo, @PathVariable Long codSec) {
        try {
            ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo));
            clienteAtributo.setId(codSec);
            return clienteAtributoCCBusiness.findById(clienteAtributo);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codCliente}/{codAtributo}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            clienteAtributoCCBusiness.delete(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/persistir", method = RequestMethod.POST)
    public ClienteAtributoCCDTO persistir(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return clienteAtributoCCBusiness.persistir(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerAtributosCliente/{codCliente}", method = RequestMethod.GET)
    public List<ClienteAtributoCCDTO> obtenerAtributosCliente(@PathVariable Long codCliente) {
        try {
            return clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerHistoricoAtributosCliente/{codCliente}/{codAtributo}", method = RequestMethod.GET)
    public List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            return clienteAtributoCCBusiness.obtenerHistoricoAtributosCliente(
                    new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente)).setAtributoObject(new AtributosDTO(codAtributo)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findMaxValue", method = RequestMethod.POST)
    public String findMaxValue(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return clienteAtributoCCBusiness.findMaxValue(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
