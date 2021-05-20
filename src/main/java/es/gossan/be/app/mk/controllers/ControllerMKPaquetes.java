package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaquetesMKBusiness;
import es.gossan.be.app.mk.mapper.PaquetesMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETES)
public class ControllerMKPaquetes extends BasicController<PaquetesMKDTO, PaquetesMKMapper, IPaquetesMKBusiness> {

    private static Logger logger = Logger.getLogger(ControllerMKPaquetes.class);

    @Autowired
    @Override
    protected void setBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        super.setBusiness(paquetesMKBusiness);
    }

    @Override
    protected PaquetesMKDTO getObjectFor(Long id) {
        return new PaquetesMKDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/obtenerPaquetes4Agrupacion/{codAgrupacion}", method = RequestMethod.GET)
    public List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(@PathVariable Long codAgrupacion) {
        try {
            PaquetesMKDTO p = new PaquetesMKDTO();
            p.setCodAgrupacion(codAgrupacion);
            return getBusiness().obtenerPaquetes4Agrupacion(p);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
