package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.clientes.business.IClienteFacturasCCBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteFacturasCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS)
public class ControllerCCClienteFacturas extends BasicController<ClienteFacturasCCDTO, ClienteFacturasCCMapper, IClienteFacturasCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCClienteFacturas.class);

    @Override
    @Autowired
    public void setBusiness(IClienteFacturasCCBusiness clienteFacturasCCBusiness) {
        super.setBusiness(clienteFacturasCCBusiness);
    }

    @Override
    protected ClienteFacturasCCDTO getObjectFor(Long id) {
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
    public ClienteFacturasCCDTO obtenerPorID(Long id) {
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
    public ClienteFacturasCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codCliente}/{contador}")
    public ClienteFacturasCCDTO obtenerPorCodClienteContador(@PathVariable Long codCliente, @PathVariable Integer contador) {
        try {
            return getBusiness().findById(new ClienteFacturasCCDTO(codCliente, contador, null));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codCliente}/{contador}")
    public void deleteCodClienteContador(@PathVariable Long codCliente, @PathVariable Integer contador) {
        try {
            ClienteFacturasCCDTO toDel = getBusiness().findById(new ClienteFacturasCCDTO(codCliente, contador, null));
            if (toDel != null)
                getBusiness().delete(toDel);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
