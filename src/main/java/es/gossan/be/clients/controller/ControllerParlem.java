package es.gossan.be.clients.controller;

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

import es.gossan.be.clients.parlem.business.DWHBusiness;
import es.gossan.be.clients.parlem.business.IParlemCatalogBusiness;
import es.gossan.be.clients.parlem.business.IParlemCrmSellsBusiness;
import es.gossan.be.clients.parlem.business.IParlemPIMBusiness;
import es.gossan.be.clients.parlem.business.IParlemPagosBusiness;
import es.gossan.be.clients.parlem.dto.AplicarCambiosPimDTO;
import es.gossan.be.clients.parlem.dto.DevolucionFacturaDTO;
import es.gossan.be.clients.parlem.dto.controller.CatalogConfigResponseDTO;
import es.gossan.be.clients.parlem.dto.crm.Customer;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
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
    @Autowired
    protected IUtilsMessages utilsMessages;

    private static final Logger logger = LoggerFactory.getLogger(ControllerParlem.class);

    @PostMapping(path = "/fec-init/")
    public void procesoInstalacion() {
        try {
            logger.info("/fec-init/");
            dwhBusiness.fechaInstalacion();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/fec-end/")
    public void procesoDesinstalacion() {
        try {
            dwhBusiness.fechaDesintalacion();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/pagar-deuda-factura/{id}/{type}")
    public void pagarDeudaFactura(@PathVariable Long id, @PathVariable String type) {
        try {
            parlemPagosBusiness.pagarDeudaFactura(id, CodigoProcesoPagoEnum.fromValueLiteral(type));
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/aplicar-devolucion-factura")
    public void aplicarDevolucionFactura(@RequestBody DevolucionFacturaDTO devolucionFactura) {
        try {
            parlemPagosBusiness.aplicarDevolucionFactura(devolucionFactura);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/aplicar-cambios-pim")
    public void aplicarCambiosPim(@RequestBody AplicarCambiosPimDTO aplicarCambiosPim) {
        try {
            parlemPIMBusiness.aplicarCambiosPim(aplicarCambiosPim);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/catalogo/sincronizar")
    public void catalogoSincronizar() {
        try {
            parlemCatalogBusiness.sincronizar();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/catalogo/configuracion/{pimBusinessKey}")
    public CatalogConfigResponseDTO catalogoConfig(@PathVariable String pimBusinessKey) {
        try {
            return parlemCatalogBusiness.configuracion(pimBusinessKey);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/crm/sells")
    public void crmSellsCreate(@RequestBody Customer customer) {
        try {
            parlemCrmSellsBusiness.create(customer);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/crm/sells/{customerId}")
    public void crmSellsDelete(@PathVariable String customerId) {
        try {
            parlemCrmSellsBusiness.delete(customerId);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
