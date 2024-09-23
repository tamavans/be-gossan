package es.gossan.be.app.cc.controllers;

import java.io.Serializable;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.cc.clientes.business.IClienteBloqueoCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEBLOQUEO)
public class ControllerCCClienteBloqueo implements Serializable {

    private static final long serialVersionUID = -2001577004205151798L;
    private static final Logger logger = LoggerFactory.getLogger(ControllerCCClienteBloqueo.class);

    @Autowired
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;

    @PostMapping(path = "/")
    public ClienteBloqueoCCDTO create(@RequestBody ClienteBloqueoCCDTO newParam) {
        try {
            return clienteBloqueoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        try {
            clienteBloqueoCCBusiness.delete(new ClienteBloqueoCCDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/bloqueado/{codCliente}")
    public Boolean bloqueado(@PathVariable Long codCliente) {
        try {
            return clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(codCliente)) > 0;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/bloqueado/incidencia/{codIncidencia}")
    public Boolean bloqueadoPorIncidencia(@PathVariable Long codIncidencia) {
        try {
            ClienteBloqueoCCDTO filtro = new ClienteBloqueoCCDTO();
            filtro.setCodIncidencia(codIncidencia);
            return clienteBloqueoCCBusiness.bloqueado(filtro) > 0;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
