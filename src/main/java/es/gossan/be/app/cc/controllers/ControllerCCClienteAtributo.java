package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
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

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCClienteAtributo.class);

    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    @GetMapping(path = "/")
    public List<ClienteAtributoCCDTO> obtenerTodos() {

        List<ClienteAtributoCCDTO> list = null;
        try {
            list = clienteAtributoCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @PostMapping(path = "/search")
    public List<ClienteAtributoCCDTO> search(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return clienteAtributoCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public ClienteAtributoCCDTO create(@RequestBody ClienteAtributoCCDTO newParam) {
        try {
            return clienteAtributoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public ClienteAtributoCCDTO update(@RequestBody ClienteAtributoCCDTO modifyParam) {

        try {
            return clienteAtributoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/{codCliente}/{codAtributo}")
    public ClienteAtributoCCDTO obtenerPorID(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            return clienteAtributoCCBusiness.findById(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/{codCliente}/{codAtributo}/{codSec}")
    public ClienteAtributoCCDTO obtenerPorIDSec(@PathVariable Long codCliente, @PathVariable Long codAtributo, @PathVariable Long codSec) {
        try {
            ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo));
            clienteAtributo.setId(codSec);
            return clienteAtributoCCBusiness.findById(clienteAtributo);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codCliente}/{codAtributo}")
    public void delete(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            clienteAtributoCCBusiness.delete(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/persistir")
    public ClienteAtributoCCDTO persistir(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return clienteAtributoCCBusiness.persistir(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerAtributosCliente/{codCliente}")
    public List<ClienteAtributoCCDTO> obtenerAtributosCliente(@PathVariable Long codCliente) {
        try {
            return clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerHistoricoAtributosCliente/{codCliente}/{codAtributo}")
    public List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            return clienteAtributoCCBusiness.obtenerHistoricoAtributosCliente(
                    new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente)).setAtributoObject(new AtributosDTO(codAtributo)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/findMaxValue")
    public String findMaxValue(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return clienteAtributoCCBusiness.findMaxValue(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
