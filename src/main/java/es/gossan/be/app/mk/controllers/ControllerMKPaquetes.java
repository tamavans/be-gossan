package es.gossan.be.app.mk.controllers;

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
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaquetesMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaquetesMKMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETES)
public class ControllerMKPaquetes extends BasicController<PaquetesMKDTO, PaquetesMKMapper, IPaquetesMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaquetes.class);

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

    @GetMapping(path = "/obtenerPaquetes4Agrupacion/{codAgrupacion}")
    public List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(@PathVariable Long codAgrupacion) {
        try {
            PaquetesMKDTO p = new PaquetesMKDTO();
            p.setCodAgrupacion(codAgrupacion);
            return getBusiness().obtenerPaquetes4Agrupacion(p);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
