package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IDescuLlamadaMKRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.DescuLlamadaMKRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK)
public class ControllerRADescuLlamadaMK extends BasicController<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper, IDescuLlamadaMKRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRADescuLlamadaMK.class);

    @Override
    @Autowired
    public void setBusiness(IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness) {
        super.setBusiness(descuLlamadaMKRABusiness);
    }

    @Override
    protected DescuLlamadaMKRADTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerPrefijos")
    public List<String> obtenerPrefijos() {
        try {
            return getBusiness().obtenerPrefijos();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
