package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CLIENTES)
public class ControllerBIClientes {

    private Logger logger = LoggerFactory.getLogger(ControllerBIClientes.class);

    @Autowired
    private IClientesBIBusiness clientesBIBusiness;

    @GetMapping(path = "/{codCliente}")
    public ClientesBIDTO obtenerPorID(@PathVariable Long codCliente) {
        try {
            return clientesBIBusiness.findById(new ClientesBIDTO(codCliente));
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
    public List<ClientesBIDTO> search(@RequestBody ClientesBIDTO dto) {
        try {
            return clientesBIBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/esta-facturado/{codCliente}/{ciclo}")
    public boolean estaFacturadoElPeriodoActual(@PathVariable Long codCliente, @PathVariable Long ciclo) {
        try {
            ClientesBIDTO cliente = new ClientesBIDTO(codCliente);
            cliente.setCiclo(new CiclosBIDTO(ciclo));
            return clientesBIBusiness.estaFacturadoElPeriodoActual(cliente);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
