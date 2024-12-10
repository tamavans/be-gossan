package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.ReferenciasRemesaCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_RE_FERENCIASREMESAS)
public class ControllerCOReferenciasRemesas extends BasicController<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper, IReferenciasRemesaCOBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOReferenciasRemesas.class);

    @Override
    @Autowired
    public void setBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        super.setBusiness(referenciasRemesaCOBusiness);
    }

    @Override
    protected ReferenciasRemesaCODTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public ReferenciasRemesaCODTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public ReferenciasRemesaCODTO create(ReferenciasRemesaCODTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ReferenciasRemesaCODTO update(ReferenciasRemesaCODTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ReferenciasRemesaCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PostMapping(path = "/establecer-mandato")
    public void establecerMandato(@RequestBody ReferenciasRemesaCODTO dto) {
        try {
            getBusiness().establecerMandato(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
