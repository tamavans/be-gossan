package es.gossan.be.clients.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.parlem.business.DWHBusiness;
import es.gossan.be.clients.parlem.business.IParlemCatalogBusiness;
import es.gossan.be.clients.parlem.business.IParlemCrmSellsBusiness;
import es.gossan.be.clients.parlem.business.IParlemPIMBusiness;
import es.gossan.be.clients.parlem.business.IParlemPagosBusiness;
import es.gossan.be.clients.parlem.dto.AplicarCambiosPimDTO;
import es.gossan.be.clients.parlem.dto.DevolucionFacturaDTO;
import es.gossan.be.clients.parlem.dto.controller.CatalogConfigResponseDTO;
import es.gossan.be.clients.parlem.dto.crm.Customer;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_PARLEM)
public class ControllerParlem {

    @Autowired
    private DWHBusiness dwhBusiness;
    @Autowired
    private IParlemPagosBusiness parlemPagosBusiness;
    @Autowired
    private IParlemPIMBusiness parlemPIMBusiness;
    @Autowired
    private IParlemCatalogBusiness parlemCatalogBusiness;
    @Autowired
    private IParlemCrmSellsBusiness parlemCrmSellsBusiness;

    private static final Logger logger = Logger.getLogger(ControllerParlem.class);

    @RequestMapping(path = "/fec-init/", method = RequestMethod.POST)
    public void procesoInstalacion() {
        try {
            logger.info("/fec-init/");
            dwhBusiness.fechaInstalacion();
        } catch (BusinessException e) {
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/fec-end/", method = RequestMethod.POST)
    public void procesoDesinstalacion() {
        try {
            dwhBusiness.fechaDesintalacion();
        } catch (BusinessException e) {
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/pagar-deuda-factura/{id}/{type}", method = RequestMethod.POST)
    public void pagarDeudaFactura(@PathVariable Long id, @PathVariable String type) {
        try {
            parlemPagosBusiness.pagarDeudaFactura(id, CodigoProcesoPagoEnum.inverseLiteral(type));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/aplicar-devolucion-factura")
    public void aplicarDevolucionFactura(@RequestBody DevolucionFacturaDTO devolucionFactura) {
        try {
            parlemPagosBusiness.aplicarDevolucionFactura(devolucionFactura);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/aplicar-cambios-pim")
    public void aplicarCambiosPim(@RequestBody AplicarCambiosPimDTO aplicarCambiosPim) {
        try {
            parlemPIMBusiness.aplicarCambiosPim(aplicarCambiosPim);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/catalogo/sincronizar")
    public void catalogoSincronizar() {
        try {
            parlemCatalogBusiness.sincronizar();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/catalogo/configuracion/{pimBusinessKey}")
    public CatalogConfigResponseDTO catalogoConfig(@PathVariable String pimBusinessKey) {
        try {
            return parlemCatalogBusiness.configuracion(pimBusinessKey);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/crm/sells")
    public void crmSellsCreate(@RequestBody Customer customer) {
        try {
            parlemCrmSellsBusiness.create(customer);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @DeleteMapping(path = "/crm/sells/{customerId}")
    public void crmSellsDelete(@PathVariable String customerId) {
        try {
            parlemCrmSellsBusiness.delete(customerId);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
