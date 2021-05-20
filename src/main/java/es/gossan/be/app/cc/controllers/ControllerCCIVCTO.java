package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVCTOCCBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVCTOCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-cto")
public class ControllerCCIVCTO extends BasicController<IVCTOCCDTO, IVCTOCCMapper, IIVCTOCCBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCIVCTO.class);

    @Override
    @Autowired
    public void setBusiness(IIVCTOCCBusiness ivCTOCCBusiness) {
        super.setBusiness(ivCTOCCBusiness);
    }

    @Override
    protected IVCTOCCDTO getObjectFor(Long id) {
        return new IVCTOCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/equiposDisponibles", method = RequestMethod.GET)
    public Integer equiposDisponibles() {
        try {
            return getBusiness().equiposDisponibles();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findAvailable/{referencia}", method = RequestMethod.GET)
    public List<IVCTOCCDTO> findAvailable(@PathVariable String referencia) {
        try {
            return getBusiness().findAvailable(new IVCTOCCDTO().setTxtReferenciaObj(referencia));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
