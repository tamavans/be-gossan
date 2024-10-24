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
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.kernel.app.mk.mapper.GRPServicioConceptoMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_GRP_SERVICIO_CONCEPTO)
public class ControllerMKGRPServicioConcepto
        extends BasicController<GRPServicioConceptoDTO, GRPServicioConceptoMapper, IGRPServicioConceptoBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKGRPServicioConcepto.class);

    @Autowired
    @Override
    protected void setBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        super.setBusiness(grpServicioConceptoBusiness);
    }

    @Override
    protected GRPServicioConceptoDTO getObjectFor(Long id) {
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
    public GRPServicioConceptoDTO obtenerPorID(Long id) {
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
    public GRPServicioConceptoDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codConcepto}/{grpServicio}/{codSec}")
    public GRPServicioConceptoDTO obtenerPorCodConceptoGrpServicioCodSec(@PathVariable Long codConcepto, @PathVariable Long grpServicio,
            @PathVariable Long codSec) {
        try {
            GRPServicioConceptoDTO filtro = new GRPServicioConceptoDTO();
            filtro.setCodSec(codSec);
            filtro.setGrupoServicio(new GRPServicioBIDTO());
            filtro.getGrupoServicio().setId(grpServicio);
            filtro.setConcepto(new ConceptosBIDTO(codConcepto));
            return getBusiness().findById(filtro);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codConcepto}/{grpServicio}/{codSec}")
    public void deleteCodConceptoGrpServicioCodSec(@PathVariable Long codConcepto, @PathVariable Long grpServicio, @PathVariable Long codSec) {
        try {
            GRPServicioConceptoDTO filtro = new GRPServicioConceptoDTO();
            filtro.setCodSec(codSec);
            filtro.setGrupoServicio(new GRPServicioBIDTO());
            filtro.getGrupoServicio().setId(grpServicio);
            filtro.setConcepto(new ConceptosBIDTO(codConcepto));
            getBusiness().delete(filtro);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
