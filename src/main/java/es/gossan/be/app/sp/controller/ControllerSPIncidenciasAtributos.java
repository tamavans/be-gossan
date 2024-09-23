package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasAtributosSPBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS)
public class ControllerSPIncidenciasAtributos {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasAtributos.class);

    @Autowired
    private IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness;

    @GetMapping(path = "/")
    public List<IncidenciasAtributosSPDTO> obtenerTodos() {

        List<IncidenciasAtributosSPDTO> list = null;
        try {
            list = incidenciasAtributosSPBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/{incidencia}/{atributo}")
    public IncidenciasAtributosSPDTO obtenerPorID(@PathVariable Long incidencia, @PathVariable Long atributo) {
        try {
            return incidenciasAtributosSPBusiness.findById(new IncidenciasAtributosSPDTO()
                    .setAtributoObject(new IncidenciasAtributosMastSPDTO(atributo)).setIncidenciaObject(new IncidenciasSPDTO(incidencia)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<IncidenciasAtributosSPDTO> search(@RequestBody IncidenciasAtributosSPDTO dto) {
        try {
            return incidenciasAtributosSPBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public IncidenciasAtributosSPDTO create(@RequestBody IncidenciasAtributosSPDTO newParam) {
        try {
            return incidenciasAtributosSPBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public IncidenciasAtributosSPDTO update(@RequestBody IncidenciasAtributosSPDTO modifyParam) {
        try {
            return incidenciasAtributosSPBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{incidencia}/{atributo}")
    public void delete(@PathVariable Long incidencia, @PathVariable Long atributo) {
        try {
            incidenciasAtributosSPBusiness.delete(new IncidenciasAtributosSPDTO().setAtributoObject(new IncidenciasAtributosMastSPDTO(atributo))
                    .setIncidenciaObject(new IncidenciasSPDTO(incidencia)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
