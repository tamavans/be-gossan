package es.gossan.be.app.mk.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaqueteCategoriaClienteMKBusiness;
import es.gossan.be.app.mk.mapper.PaqueteCategoriaClienteMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaqueteCategoriaClienteMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/paquetes-cat-cliente")
public class ControllerMKPaqueteCatCliente
        extends BasicController<PaqueteCategoriaClienteMKDTO, PaqueteCategoriaClienteMKMapper, IPaqueteCategoriaClienteMKBusiness> {

    private static Logger logger = Logger.getLogger(ControllerMKPaqueteCatCliente.class);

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

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public PaqueteCategoriaClienteMKDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @RequestMapping(path = "/{codPaquete}/{catCliente}", method = RequestMethod.GET)
    public PaqueteCategoriaClienteMKDTO getById(@PathVariable Long codPaquete, @PathVariable Long catCliente) {
        try {
            return getBusiness().findById(new PaqueteCategoriaClienteMKDTO(codPaquete, catCliente));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @RequestMapping(path = "/{codPaquete}/{catCliente}", method = RequestMethod.DELETE)
    public void deleteById(@PathVariable Long codPaquete, @PathVariable Long catCliente) {
        try {
            getBusiness().delete(new PaqueteCategoriaClienteMKDTO(codPaquete, catCliente));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
