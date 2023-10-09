package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IViewFacturaBIBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_VIEWFACTURA)
public class ControllerBIViewFactura {
    private static Logger logger = Logger.getLogger(ControllerBIViewFactura.class);

    @Autowired
    private IViewFacturaBIBusiness viewFacturaBIBusiness;

    @RequestMapping(path = "/findFacturasByCliente/{codCliente}", method = RequestMethod.GET)
    public List<ViewFacturaBIDTO> findFacturasByCliente(@PathVariable long codCliente) {

        List<ViewFacturaBIDTO> list = null;
        try {
            ViewFacturaBIDTO dto = new ViewFacturaBIDTO();
            dto.setCodCliente(codCliente);
            list = viewFacturaBIBusiness.findFacturasByCliente(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/findFacturasByCliente/{codCliente}/{max}", method = RequestMethod.GET)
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
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

}
