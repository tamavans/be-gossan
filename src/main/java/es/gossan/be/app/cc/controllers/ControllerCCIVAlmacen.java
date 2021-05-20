package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVAlmacenCCBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVAlmacenCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-almacen")
public class ControllerCCIVAlmacen extends BasicController<IVAlmacenCCDTO, IVAlmacenCCMapper, IIVAlmacenCCBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCCIVAlmacen.class);

    @Autowired
    @Override
    protected void setBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        super.setBusiness(ivAlmacenCCBusiness);
    }

    @Override
    protected IVAlmacenCCDTO getObjectFor(Long id) {
        return new IVAlmacenCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/obtenerAlmacenesPorAticulo/{codArticulo}", method = RequestMethod.GET)
    public List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(@PathVariable Long codArticulo) {
        try {
            IVAlmacenCCDTO criteria = new IVAlmacenCCDTO();
            criteria.setCodArticulo(codArticulo);
            return getBusiness().obtenerAlmacenesPorAticulo(criteria);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
