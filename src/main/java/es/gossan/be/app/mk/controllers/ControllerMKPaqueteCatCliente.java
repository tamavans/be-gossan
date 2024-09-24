package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.mk.business.IPaqueteCategoriaClienteMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteCategoriaClienteMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PaqueteCategoriaClienteMKDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE)
public class ControllerMKPaqueteCatCliente
        extends BasicController<PaqueteCategoriaClienteMKDTO, PaqueteCategoriaClienteMKMapper, IPaqueteCategoriaClienteMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteCatCliente.class);

    @Autowired
    @Override
    protected void setBusiness(IPaqueteCategoriaClienteMKBusiness paqueteCategoriaClienteMKBusiness) {
        super.setBusiness(paqueteCategoriaClienteMKBusiness);
    }

    @Override
    protected PaqueteCategoriaClienteMKDTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public PaqueteCategoriaClienteMKDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @GetMapping(path = "/{codPaquete}/{catCliente}")
    public PaqueteCategoriaClienteMKDTO getById(@PathVariable Long codPaquete, @PathVariable Long catCliente) {
        try {
            return getBusiness().findById(new PaqueteCategoriaClienteMKDTO(codPaquete, catCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @DeleteMapping(path = "/{codPaquete}/{catCliente}")
    public void deleteById(@PathVariable Long codPaquete, @PathVariable Long catCliente) {
        try {
            getBusiness().delete(new PaqueteCategoriaClienteMKDTO(codPaquete, catCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public PaqueteCategoriaClienteMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }
}
