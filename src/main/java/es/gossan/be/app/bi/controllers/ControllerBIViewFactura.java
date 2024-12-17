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
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IViewFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_VIEWFACTURA)
public class ControllerBIViewFactura extends BasicController<ViewFacturaBIDTO, ViewFacturaBIMapper, IViewFacturaBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIViewFactura.class);

    @Override
    @Autowired
    public void setBusiness(IViewFacturaBIBusiness viewFacturaBIBusiness) {
        super.setBusiness(viewFacturaBIBusiness);
    }

    @Override
    protected ViewFacturaBIDTO getObjectFor(Long id) {
        return new ViewFacturaBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<ViewFacturaBIDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ViewFacturaBIDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<ViewFacturaBIDTO> search(ViewFacturaBIDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ViewFacturaBIDTO create(ViewFacturaBIDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ViewFacturaBIDTO update(ViewFacturaBIDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ViewFacturaBIDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/findFacturasByCliente/{codCliente}")
    public List<ViewFacturaBIDTO> findFacturasByCliente(@PathVariable long codCliente) {
        try {
            ViewFacturaBIDTO dto = new ViewFacturaBIDTO();
            dto.setCodCliente(codCliente);
            return getBusiness().findFacturasByCliente(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/findFacturasByCliente/{codCliente}/{max}")
    public List<ViewFacturaBIDTO> findFacturasByCliente(@PathVariable long codCliente, @PathVariable int max) {
        try {
            ViewFacturaBIDTO dto = new ViewFacturaBIDTO();
            dto.setCodCliente(codCliente);
            if (max > 0)
                dto.setMax(max);

            return getBusiness().findFacturasByCliente(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
