package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteAtributoCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO)
public class ControllerCCClienteAtributo extends BasicController<ClienteAtributoCCDTO, ClienteAtributoCCMapper, IClienteAtributoCCBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCClienteAtributo.class);

    @Override
    @Autowired
    public void setBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        super.setBusiness(clienteAtributoCCBusiness);
    }

    @Override
    protected ClienteAtributoCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public ClienteAtributoCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ClienteAtributoCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codCliente}/{codAtributo}")
    public ClienteAtributoCCDTO obtenerPorCodClienteCodAtributo(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            return getBusiness().findById(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{codCliente}/{codAtributo}/{codSec}")
    public ClienteAtributoCCDTO obtenerPorCodClienteCodAtributoCodSec(@PathVariable Long codCliente, @PathVariable Long codAtributo,
            @PathVariable Long codSec) {
        try {
            ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo));
            clienteAtributo.setId(codSec);
            return getBusiness().findById(clienteAtributo);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codCliente}/{codAtributo}")
    public void deleteCodClienteCodAtributo(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            getBusiness().delete(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(codAtributo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/persistir")
    public ClienteAtributoCCDTO persistir(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return getBusiness().persistir(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAtributosCliente/{codCliente}")
    public List<ClienteAtributoCCDTO> obtenerAtributosCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerAtributosCliente(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerHistoricoAtributosCliente/{codCliente}/{codAtributo}")
    public List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(@PathVariable Long codCliente, @PathVariable Long codAtributo) {
        try {
            return getBusiness().obtenerHistoricoAtributosCliente(
                    ClienteAtributoCCDTO.builder().cliente(new ClienteCCDTO(codCliente)).atributo(new AtributosDTO(codAtributo)).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/findMaxValue")
    public String findMaxValue(@RequestBody ClienteAtributoCCDTO dto) {
        try {
            return getBusiness().findMaxValue(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
