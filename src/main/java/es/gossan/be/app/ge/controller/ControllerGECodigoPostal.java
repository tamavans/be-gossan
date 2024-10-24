package es.gossan.be.app.ge.controller;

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
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.ICodigoPostalGEBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.CodigoPostalGEMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_CODIGO_POSTAL)
public class ControllerGECodigoPostal extends BasicController<CodigoPostalGEDTO, CodigoPostalGEMapper, ICodigoPostalGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGECodigoPostal.class);

    @Override
    @Autowired
    public void setBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        super.setBusiness(codigoPostalGEBusiness);
    }

    @Override
    protected CodigoPostalGEDTO getObjectFor(Long id) {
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
    public CodigoPostalGEDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CodigoPostalGEDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codPostal}/{codLocalidad}")
    public CodigoPostalGEDTO obtenerPorCodPostalCodLocalidad(@PathVariable String codPostal, @PathVariable Long codLocalidad) {
        try {
            CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();
            codigoPostal.setLocalidadGEDTO(new LocalidadGEDTO(codLocalidad));
            codigoPostal.setCodPostal(codPostal);
            return super.getBusiness().find(codigoPostal).get(0);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPostal}/{codLocalidad}")
    public void deleteCodPostalCodLocalidad(@PathVariable String codPostal, @PathVariable Long codLocalidad) {
        try {
            CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();
            codigoPostal.setLocalidadGEDTO(new LocalidadGEDTO(codLocalidad));
            codigoPostal.setCodPostal(codPostal);
            super.getBusiness().delete(codigoPostal);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}