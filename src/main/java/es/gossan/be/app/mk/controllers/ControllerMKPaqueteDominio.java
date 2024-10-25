package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteDominioMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteDominioMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO)
public class ControllerMKPaqueteDominio extends BasicController<PaqueteDominioMKDTO, PaqueteDominioMKMapper, IPaqueteDominioMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteDominio.class);

    @Override
    @Autowired
    public void setBusiness(IPaqueteDominioMKBusiness paqueteDominioMKBusiness) {
        super.setBusiness(paqueteDominioMKBusiness);
    }

    @Override
    protected PaqueteDominioMKDTO getObjectFor(Long id) {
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
    public PaqueteDominioMKDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public PaqueteDominioMKDTO update(PaqueteDominioMKDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteDominioMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codPaquete}/{codDominio}")
    public PaqueteDominioMKDTO obtenerPorCodPaqueteCodDominio(@PathVariable Long codPaquete, @PathVariable Long codDominio) {
        try {
            PaqueteDominioMKDTO pd = new PaqueteDominioMKDTO();
            pd.setPaquete(new PaquetesMKDTO(codPaquete));
            pd.setDominio(codDominio);
            pd.setId(-1l); // Es necesario indicar un id para poder ejecutar la petición, establezco uno por defecto
            return getBusiness().findById(pd);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codDominio}")
    public void deleteCodPaqueteCodDominio(@PathVariable Long codPaquete, @PathVariable Long codDominio) {
        try {
            PaqueteDominioMKDTO pd = new PaqueteDominioMKDTO();
            pd.setPaquete(new PaquetesMKDTO(codPaquete));
            pd.setDominio(codDominio);
            getBusiness().delete(pd);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/dominio/{codDominio}")
    public void deleteDominio(@PathVariable Long codDominio) {
        try {
            PaqueteDominioMKDTO pd = new PaqueteDominioMKDTO();
            pd.setDominio(codDominio);
            getBusiness().delete(pd);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
