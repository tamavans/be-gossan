package es.gossan.be.app.mk.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaqueteCategoriaClienteMKBusiness;
import es.gossan.be.app.mk.mapper.PaqueteCategoriaClienteMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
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
    @GetMapping(path = "/{id}")
    // TO-DO No extender para evitar lanzar escepciones por métodos no implementados
    public PaqueteCategoriaClienteMKDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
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

    @Override
    @DeleteMapping(path = "/{id}")
    // TO-DO No extender para evitar lanzar escepciones por métodos no implementados
    public void delete(@PathVariable Long id) {
        throw new BadRequestException();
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
}
