package es.gossan.be.app.sp.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasAtributosSPBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/sp/incidencia-atributo")
public class ControllerSPIncidenciasAtributos {

    private static final Logger logger = Logger.getLogger(ControllerSPIncidenciasAtributos.class);

    @Autowired
    private IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<IncidenciasAtributosSPDTO> obtenerTodos() {

        List<IncidenciasAtributosSPDTO> list = null;
        try {
            list = incidenciasAtributosSPBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/{incidencia}/{atributo}", method = RequestMethod.GET)
    public IncidenciasAtributosSPDTO obtenerPorID(@PathVariable Long incidencia, @PathVariable Long atributo) {
        try {
            return incidenciasAtributosSPBusiness.findById(new IncidenciasAtributosSPDTO()
                    .setAtributoObject(new IncidenciasAtributosMastSPDTO(atributo)).setIncidenciaObject(new IncidenciasSPDTO(incidencia)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<IncidenciasAtributosSPDTO> search(@RequestBody IncidenciasAtributosSPDTO dto) {
        try {
            return incidenciasAtributosSPBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public IncidenciasAtributosSPDTO create(@RequestBody IncidenciasAtributosSPDTO newParam) {
        try {
            return incidenciasAtributosSPBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public IncidenciasAtributosSPDTO update(@RequestBody IncidenciasAtributosSPDTO modifyParam) {
        try {
            return incidenciasAtributosSPBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{incidencia}/{atributo}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long incidencia, @PathVariable Long atributo) {
        try {
            incidenciasAtributosSPBusiness.delete(new IncidenciasAtributosSPDTO().setAtributoObject(new IncidenciasAtributosMastSPDTO(atributo))
                    .setIncidenciaObject(new IncidenciasSPDTO(incidencia)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
