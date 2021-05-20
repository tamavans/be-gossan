package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVArticulosCCBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-articulo")
public class ControllerCCIVArticulo extends BasicController<IVArticulosCCDTO, IVArticulosCCMapper, IIVArticulosCCBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCIVArticulo.class);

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

    @RequestMapping(path = "/getComboArticulosCC", method = RequestMethod.GET)
    public List<IVArticulosCCDTO> getComboArticulosCC() {
        List<IVArticulosCCDTO> list = null;
        try {
            list = getBusiness().getComboArticulosCC();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @RequestMapping(path = "/buscarPorConcepto/{id}", method = RequestMethod.GET)
    public IVArticulosCCDTO buscarPorConcepto(@PathVariable Long id) {
        try {
            IVArticulosCCDTO dto = new IVArticulosCCDTO();
            dto.setConcepto(new ConceptosBIDTO(id));
            return getBusiness().buscarPorConcepto(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findArticuloMarcaModelo/{name}", method = RequestMethod.GET)
    public List<IVArticulosCCDTO> findArticuloMarcaModelo(@PathVariable String name) {
        try {
            return getBusiness().findArticuloMarcaModelo(new IVArticulosCCDTO(null, name));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findByIdMin/{id}", method = RequestMethod.GET)
    public IVArticulosCCDTO findByIdMin(@PathVariable Long id) {
        try {
            return getBusiness().findByIdMin(new IVArticulosCCDTO(id));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
