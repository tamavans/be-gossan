package es.gossan.be.app.ra.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ra.tarificacion.PTarifDTarifServiciosRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IPTarifDTarifServiciosRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.PTarifDTarifServiciosRAMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS)
public class ControllerRAPTarifDTarifServicios
        extends BasicController<PTarifDTarifServiciosRADTO, PTarifDTarifServiciosRAMapper, IPTarifDTarifServiciosRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAPTarifDTarifServicios.class);

    @Override
    @Autowired
    public void setBusiness(IPTarifDTarifServiciosRABusiness pTarifDTarifServiciosRABusiness) {
        super.setBusiness(pTarifDTarifServiciosRABusiness);
    }

    @Override
    protected PTarifDTarifServiciosRADTO getObjectFor(Long id) {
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
    public PTarifDTarifServiciosRADTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PTarifDTarifServiciosRADTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/")
    public void delete(@RequestBody PTarifDTarifServiciosRADTO dto) {
        try {
            getBusiness().delete(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
