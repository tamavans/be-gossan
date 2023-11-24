package es.gossan.be.app.mk.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaqueteAgrupacionesMKBusiness;
import es.gossan.be.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/paquetes-agrupaciones")
public class ControllerMKPaqueteAgrupaciones
        extends BasicController<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper, IPaqueteAgrupacionesMKBusiness> {

    private static Logger logger = Logger.getLogger(ControllerMKPaqueteAgrupaciones.class);

    @Autowired
    @Override
    protected void setBusiness(IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness) {
        super.setBusiness(paqueteAgrupacionesMKBusiness);
    }

    @Override
    protected PaqueteAgrupacionesMKDTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @GetMapping(path = "/{id}")
    // TO-DO No extender para evitar lanzar escepciones por métodos no implementados
    public PaqueteAgrupacionesMKDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @GetMapping(path = "/{codPaquete}/{codAgrupacion}")
    public PaqueteAgrupacionesMKDTO getById(@PathVariable Long codPaquete, @PathVariable Long codAgrupacion) {
        try {
            return getBusiness().findById(new PaqueteAgrupacionesMKDTO(codPaquete, codAgrupacion));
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

    @DeleteMapping(path = "/{codPaquete}/{codAgrupacion}")
    public void deleteById(@PathVariable Long codPaquete, @PathVariable Long codAgrupacion) {
        try {
            getBusiness().delete(new PaqueteAgrupacionesMKDTO(codPaquete, codAgrupacion));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/borrarPorPaquete/{codPaquete}")
    public void borrarPorPaquete(@PathVariable Long codPaquete) {
        try {
            getBusiness().borrarPorPaquete(new PaqueteAgrupacionesMKDTO(codPaquete, null));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
