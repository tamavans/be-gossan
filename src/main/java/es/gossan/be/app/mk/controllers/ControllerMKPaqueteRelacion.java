package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PaqueteRelacionMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteRelacionMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteRelacionMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETE_RELACION)
public class ControllerMKPaqueteRelacion extends BasicController<PaqueteRelacionMKDTO, PaqueteRelacionMKMapper, IPaqueteRelacionMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteRelacion.class);

    @Override
    @Autowired
    public void setBusiness(IPaqueteRelacionMKBusiness paqueteRelacionMKBusiness) {
        super.setBusiness(paqueteRelacionMKBusiness);
    }

    @Override
    protected PaqueteRelacionMKDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    public List<PaqueteRelacionMKDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteRelacionMKDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public PaqueteRelacionMKDTO create(PaqueteRelacionMKDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteRelacionMKDTO update(PaqueteRelacionMKDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteRelacionMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }
}
