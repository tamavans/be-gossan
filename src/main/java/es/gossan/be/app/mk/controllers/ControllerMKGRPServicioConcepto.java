package es.gossan.be.app.mk.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.be.app.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/grp-servicio-concepto")
public class ControllerMKGRPServicioConcepto
        extends BasicController<GRPServicioConceptoDTO, GRPServicioConceptoMapper, IGRPServicioConceptoBusiness> {

    private static Logger logger = Logger.getLogger(ControllerMKGRPServicioConcepto.class);

    @Autowired
    @Override
    protected void setBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        super.setBusiness(grpServicioConceptoBusiness);
    }

    @Override
    protected GRPServicioConceptoDTO getObjectFor(Long id) {
        throw new BadRequestException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/{codConcepto}/{grpServicio}/{codSec}", method = RequestMethod.GET)
    public GRPServicioConceptoDTO getById(@PathVariable Long codConcepto, @PathVariable Long grpServicio, @PathVariable Long codSec) {
        try {
            GRPServicioConceptoDTO filtro = new GRPServicioConceptoDTO();
            filtro.setCodSec(codSec);
            filtro.setGrupoServicio(new GRPServicioBIDTO());
            filtro.getGrupoServicio().setId(grpServicio);
            filtro.setConcepto(new ConceptosBIDTO(codConcepto));
            return getBusiness().findById(filtro);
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

    @RequestMapping(path = "/{codConcepto}/{grpServicio}/{codSec}", method = RequestMethod.DELETE)
    public void deleteById(@PathVariable Long codConcepto, @PathVariable Long grpServicio, @PathVariable Long codSec) {
        try {
            GRPServicioConceptoDTO filtro = new GRPServicioConceptoDTO();
            filtro.setCodSec(codSec);
            filtro.setGrupoServicio(new GRPServicioBIDTO());
            filtro.getGrupoServicio().setId(grpServicio);
            filtro.setConcepto(new ConceptosBIDTO(codConcepto));
            getBusiness().delete(filtro);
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
