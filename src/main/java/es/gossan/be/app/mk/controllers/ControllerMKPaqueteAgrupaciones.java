package es.gossan.be.app.mk.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaqueteAgrupacionesMKBusiness;
import es.gossan.be.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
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
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public PaqueteAgrupacionesMKDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @RequestMapping(path = "/{codPaquete}/{codAgrupacion}", method = RequestMethod.GET)
    public PaqueteAgrupacionesMKDTO getById(@PathVariable Long codPaquete, @PathVariable Long codAgrupacion) {
        try {
            return getBusiness().findById(new PaqueteAgrupacionesMKDTO(codPaquete, codAgrupacion));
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

    @RequestMapping(path = "/{codPaquete}/{codAgrupacion}", method = RequestMethod.DELETE)
    public void deleteById(@PathVariable Long codPaquete, @PathVariable Long codAgrupacion) {
        try {
            getBusiness().delete(new PaqueteAgrupacionesMKDTO(codPaquete, codAgrupacion));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/borrarPorPaquete/{codPaquete}", method = RequestMethod.DELETE)
    public void borrarPorPaquete(@PathVariable Long codPaquete) {
        try {
            getBusiness().borrarPorPaquete(new PaqueteAgrupacionesMKDTO(codPaquete, null));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
