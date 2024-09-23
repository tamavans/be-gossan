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

import es.gossan.be.app.cc.clientes.business.IClienteFacturasCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS)
public class ControllerCCClienteFacturas {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCClienteFacturas.class);

    @Autowired
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;

    @GetMapping(path = "/")
    public List<ClienteFacturasCCDTO> obtenerTodos() {

        List<ClienteFacturasCCDTO> list = null;
        try {
            list = clienteFacturasCCBusiness.findAll(null);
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

    @GetMapping(path = "/{codCliente}/{contador}")
    public ClienteFacturasCCDTO obtenerPorID(@PathVariable Long codCliente, @PathVariable Integer contador) {
        try {
            return clienteFacturasCCBusiness.findById(new ClienteFacturasCCDTO(codCliente, contador, null));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<ClienteFacturasCCDTO> search(@RequestBody ClienteFacturasCCDTO dto) {
        try {
            return clienteFacturasCCBusiness.find(dto);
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
    public ClienteFacturasCCDTO create(@RequestBody ClienteFacturasCCDTO newParam) {
        try {
            return clienteFacturasCCBusiness.create(newParam);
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
    public ClienteFacturasCCDTO update(@RequestBody ClienteFacturasCCDTO modifyParam) {

        try {
            return clienteFacturasCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codCliente}/{contador}")
    public void delete(@PathVariable Long codCliente, @PathVariable Integer contador) {
        try {
            ClienteFacturasCCDTO toDel = clienteFacturasCCBusiness.findById(new ClienteFacturasCCDTO(codCliente, contador, null));
            if (toDel != null)
                clienteFacturasCCBusiness.delete(toDel);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
