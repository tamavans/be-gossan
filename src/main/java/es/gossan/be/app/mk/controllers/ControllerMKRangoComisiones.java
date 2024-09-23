package es.gossan.be.app.mk.controllers;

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

import es.gossan.kernel.app.mk.business.IRangoComisionesMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/rango-comisiones")
public class ControllerMKRangoComisiones {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKRangoComisiones.class);

    @Autowired
    private IRangoComisionesMKBusiness rangoComisionesMKBusiness;

    @GetMapping(path = "/")
    public List<RangoComisionesMKDTO> obtenerTodos() {

        List<RangoComisionesMKDTO> list = null;
        try {
            list = rangoComisionesMKBusiness.findAll(null);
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

    @GetMapping(path = "/{codRango}")
    public RangoComisionesMKDTO obtenerPorID(@PathVariable Long codRango) {
        try {
            RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
            rangoComisiones.setId(codRango);
            return rangoComisionesMKBusiness.findById(rangoComisiones);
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
    public List<RangoComisionesMKDTO> search(@RequestBody RangoComisionesMKDTO dto) {
        try {
            return rangoComisionesMKBusiness.find(dto);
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
    public RangoComisionesMKDTO create(@RequestBody RangoComisionesMKDTO newParam) {
        try {
            return rangoComisionesMKBusiness.create(newParam);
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
    public RangoComisionesMKDTO update(@RequestBody RangoComisionesMKDTO modifyParam) {
        try {
            return rangoComisionesMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codRango}")
    public void delete(@PathVariable Long codRango) {
        try {
            RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
            rangoComisiones.setId(codRango);
            rangoComisionesMKBusiness.delete(rangoComisiones);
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
