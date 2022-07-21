package es.gossan.be.app.cc.controllers;

import java.io.Serializable;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IClienteBloqueoCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/cliente-bloqueo")
public class ControllerCCClienteBloqueo implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2001577004205151798L;
    private static final Logger logger = Logger.getLogger(ControllerCCClienteBloqueo.class);

    @Autowired
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public ClienteBloqueoCCDTO create(@RequestBody ClienteBloqueoCCDTO newParam) {
        try {
            return clienteBloqueoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        try {
            clienteBloqueoCCBusiness.delete(new ClienteBloqueoCCDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/bloqueado/{codCliente}", method = RequestMethod.GET)
    public Boolean bloqueado(@PathVariable Long codCliente) {
        try {
            return clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(codCliente)) > 0;
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/bloqueado/incidencia/{codIncidencia}", method = RequestMethod.GET)
    public Boolean bloqueadoPorIncidencia(@PathVariable Long codIncidencia) {
        try {
            ClienteBloqueoCCDTO filtro = new ClienteBloqueoCCDTO();
            filtro.setCodIncidencia(codIncidencia);
            return clienteBloqueoCCBusiness.bloqueado(filtro) > 0;
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
