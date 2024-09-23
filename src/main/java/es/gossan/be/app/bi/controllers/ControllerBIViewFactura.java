package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IViewFacturaBIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_VIEWFACTURA)
public class ControllerBIViewFactura {
    private static Logger logger = LoggerFactory.getLogger(ControllerBIViewFactura.class);

    @Autowired
    private IViewFacturaBIBusiness viewFacturaBIBusiness;

    @GetMapping(path = "/findFacturasByCliente/{codCliente}")
    public List<ViewFacturaBIDTO> findFacturasByCliente(@PathVariable long codCliente) {

        List<ViewFacturaBIDTO> list = null;
        try {
            ViewFacturaBIDTO dto = new ViewFacturaBIDTO();
            dto.setCodCliente(codCliente);
            list = viewFacturaBIBusiness.findFacturasByCliente(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/findFacturasByCliente/{codCliente}/{max}")
    public List<ViewFacturaBIDTO> findFacturasByCliente(@PathVariable long codCliente, @PathVariable int max) {

        List<ViewFacturaBIDTO> list = null;
        try {
            ViewFacturaBIDTO dto = new ViewFacturaBIDTO();
            dto.setCodCliente(codCliente);
            if (max > 0)
                dto.setMax(max);
            list = viewFacturaBIBusiness.findFacturasByCliente(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }
}
