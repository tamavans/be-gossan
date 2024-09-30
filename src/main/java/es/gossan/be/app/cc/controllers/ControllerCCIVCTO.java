package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVCTOCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVCTO)
public class ControllerCCIVCTO extends BasicController<IVCTOCCDTO, IVCTOCCMapper, IIVCTOCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVCTO.class);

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

    @GetMapping(path = "/equiposDisponibles")
    public Integer equiposDisponibles() {
        try {
            return getBusiness().equiposDisponibles();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/findAvailable/{referencia}")
    public List<IVCTOCCDTO> findAvailable(@PathVariable String referencia) {
        try {
            return getBusiness().findAvailable(new IVCTOCCDTO().setTxtReferenciaObj(referencia));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
