package es.gossan.be.app.cc.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVOrdenListaCCBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-orden-lista")
public class ControllerCCIVOrdenesLista extends BasicController<IVOrdenListaCCDTO, IVOrdenListaCCMapper, IIVOrdenListaCCBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCIVOrdenesLista.class);

    @Override
    @Autowired
    public void setBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        super.setBusiness(ivOrdenListaCCBusiness);
    }

    @Override
    protected IVOrdenListaCCDTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public IVOrdenListaCCDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @RequestMapping(path = "/{codOrden}/{codSeq}", method = RequestMethod.GET)
    public IVOrdenListaCCDTO obtenerPorOrdenCodSeq(@PathVariable Long codOrden, @PathVariable Long codSeq) {
        try {
            return getBusiness().findById(new IVOrdenListaCCDTO(codOrden, codSeq));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codOrden}/{codSeq}", method = RequestMethod.DELETE)
    public void deleteOrdenCodSeq(@PathVariable Long codOrden, @PathVariable Long codSeq) {
        try {
            getBusiness().delete(new IVOrdenListaCCDTO(codOrden, codSeq));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
