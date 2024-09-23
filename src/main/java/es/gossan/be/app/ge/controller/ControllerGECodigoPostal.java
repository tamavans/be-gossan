package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.ge.direccion.business.ICodigoPostalGEBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.CodigoPostalGEMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ge/direccion/codigoPostal")
public class ControllerGECodigoPostal extends BasicController<CodigoPostalGEDTO, CodigoPostalGEMapper, ICodigoPostalGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGECodigoPostal.class);

    @Override
    @Autowired
    public void setBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        super.setBusiness(codigoPostalGEBusiness);
    }

    @Override
    protected CodigoPostalGEDTO getObjectFor(Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @GetMapping(path = "/{id}")
    // TO-DO No extender para evitar lanzar excepciones en métdos no implementados
    public CodigoPostalGEDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @GetMapping(path = "/{codPostal}/{codLocalidad}")
    public CodigoPostalGEDTO obtenerPorID(@PathVariable String codPostal, @PathVariable Long codLocalidad) {
        try {
            CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();
            codigoPostal.setLocalidadGEDTO(new LocalidadGEDTO(codLocalidad));
            codigoPostal.setCodPostal(codPostal);
            return super.getBusiness().find(codigoPostal).get(0);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codPostal}/{codLocalidad}")
    public void delete(@PathVariable String codPostal, @PathVariable Long codLocalidad) {
        try {
            CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();
            codigoPostal.setLocalidadGEDTO(new LocalidadGEDTO(codLocalidad));
            codigoPostal.setCodPostal(codPostal);
            super.getBusiness().delete(codigoPostal);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}