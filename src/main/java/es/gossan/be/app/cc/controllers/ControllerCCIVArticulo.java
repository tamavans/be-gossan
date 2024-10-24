package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVArticulosCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVArticulosCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVARTICULO)
public class ControllerCCIVArticulo extends BasicController<IVArticulosCCDTO, IVArticulosCCMapper, IIVArticulosCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVArticulo.class);

    @Autowired
    @Override
    protected void setBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        super.setBusiness(ivArticulosCCBusiness);
    }

    @Override
    protected IVArticulosCCDTO getObjectFor(Long id) {
        return new IVArticulosCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/getComboArticulosCC")
    public List<IVArticulosCCDTO> getComboArticulosCC() {
        try {
            return getBusiness().getComboArticulosCC();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/buscarPorConcepto/{id}")
    public IVArticulosCCDTO buscarPorConcepto(@PathVariable Long id) {
        try {
            IVArticulosCCDTO dto = new IVArticulosCCDTO();
            dto.setConcepto(new ConceptosBIDTO(id));
            return getBusiness().buscarPorConcepto(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/findArticuloMarcaModelo/{name}")
    public List<IVArticulosCCDTO> findArticuloMarcaModelo(@PathVariable String name) {
        try {
            return getBusiness().findArticuloMarcaModelo(new IVArticulosCCDTO(null, name));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/findByIdMin/{id}")
    public IVArticulosCCDTO findByIdMin(@PathVariable Long id) {
        try {
            return getBusiness().findByIdMin(new IVArticulosCCDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
