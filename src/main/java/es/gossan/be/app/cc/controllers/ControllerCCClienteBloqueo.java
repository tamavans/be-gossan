package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.clientes.business.IClienteBloqueoCCBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteBloqueoCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEBLOQUEO)
public class ControllerCCClienteBloqueo extends BasicController<ClienteBloqueoCCDTO, ClienteBloqueoCCMapper, IClienteBloqueoCCBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCClienteBloqueo.class);

    @Override
    @Autowired
    public void setBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        super.setBusiness(clienteBloqueoCCBusiness);
    }

    @Override
    protected ClienteBloqueoCCDTO getObjectFor(Long id) {
        return new ClienteBloqueoCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<ClienteBloqueoCCDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ClienteBloqueoCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<ClienteBloqueoCCDTO> search(ClienteBloqueoCCDTO dto) {
        throw new ServiceUnavailableException();
    }

    // create

    @ApiIgnore
    @Override
    public ClienteBloqueoCCDTO update(ClienteBloqueoCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    // delete

    @ApiIgnore
    @Override
    public ClienteBloqueoCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/bloqueado/{codCliente}")
    public Boolean bloqueado(@PathVariable Long codCliente) {
        try {
            return getBusiness().bloqueado(new ClienteBloqueoCCDTO(codCliente)) > 0;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/bloqueado/incidencia/{codIncidencia}")
    public Boolean bloqueadoPorIncidencia(@PathVariable Long codIncidencia) {
        try {
            ClienteBloqueoCCDTO filtro = new ClienteBloqueoCCDTO();
            filtro.setCodIncidencia(codIncidencia);
            return getBusiness().bloqueado(filtro) > 0;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
