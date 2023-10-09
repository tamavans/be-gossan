package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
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

    private Logger logger = Logger.getLogger(ControllerBIClientes.class);

    @Autowired
    private IClientesBIBusiness clientesBIBusiness;

    @RequestMapping(path = "/{codCliente}", method = RequestMethod.GET)
    public ClientesBIDTO obtenerPorID(@PathVariable Long codCliente) {
        try {
            return clientesBIBusiness.findById(new ClientesBIDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<ClientesBIDTO> search(@RequestBody ClientesBIDTO dto) {
        try {
            return clientesBIBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/esta-facturado/{codCliente}/{ciclo}", method = RequestMethod.GET)
    public boolean estaFacturadoElPeriodoActual(@PathVariable Long codCliente, @PathVariable Long ciclo) {
        try {
            ClientesBIDTO cliente = new ClientesBIDTO(codCliente);
            cliente.setCiclo(new CiclosBIDTO(ciclo));
            return clientesBIBusiness.estaFacturadoElPeriodoActual(cliente);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
