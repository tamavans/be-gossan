package es.gossan.be.app.bi.controllers;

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
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.ClientesBIMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CLIENTES)
public class ControllerBIClientes extends BasicController<ClientesBIDTO, ClientesBIMapper, IClientesBIBusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerBIClientes.class);

    @Override
    @Autowired
    public void setBusiness(IClientesBIBusiness clientesBIBusiness) {
        super.setBusiness(clientesBIBusiness);
    }

    @Override
    protected ClientesBIDTO getObjectFor(Long id) {
        return new ClientesBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<ClientesBIDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    public ClientesBIDTO create(ClientesBIDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ClientesBIDTO update(ClientesBIDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ClientesBIDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/esta-facturado/{codCliente}/{ciclo}")
    public boolean estaFacturadoElPeriodoActual(@PathVariable Long codCliente, @PathVariable Long ciclo) {
        try {
            ClientesBIDTO cliente = new ClientesBIDTO(codCliente);
            cliente.setCiclo(new CiclosBIDTO(ciclo));
            return getBusiness().estaFacturadoElPeriodoActual(cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
