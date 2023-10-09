package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaqueteDominioMKBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO)
public class ControllerMKPaqueteDominio {

    private static Logger logger = Logger.getLogger(ControllerMKPaqueteDominio.class);

    @Autowired
    private IPaqueteDominioMKBusiness paqueteDominioMKBusiness;

    @GetMapping(path = "/")
    public List<PaqueteDominioMKDTO> obtenerTodos() {

        List<PaqueteDominioMKDTO> list = null;
        try {
            list = paqueteDominioMKBusiness.findAll(null);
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

    @GetMapping(path = "/{codPaquete}/{codDominio}")
    public PaqueteDominioMKDTO obtenerPorID(@PathVariable Long codPaquete, @PathVariable Long codDominio) {
        try {

            PaqueteDominioMKDTO pd = new PaqueteDominioMKDTO();
            pd.setPaquete(new PaquetesMKDTO(codPaquete));
            pd.setDominio(codDominio);
            pd.setId(-1l); // Es necesario indicar un id para poder ejecutar la petición, establezco uno por defecto
            return paqueteDominioMKBusiness.findById(pd);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/")
    public PaqueteDominioMKDTO create(@RequestBody PaqueteDominioMKDTO newParam) {
        try {
            return paqueteDominioMKBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    // se usa en la gestión de paquetes
    @DeleteMapping(path = "/{codPaquete}/{codDominio}")
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codDominio) {
        try {
            PaqueteDominioMKDTO pd = new PaqueteDominioMKDTO();
            pd.setPaquete(new PaquetesMKDTO(codPaquete));
            pd.setDominio(codDominio);
            paqueteDominioMKBusiness.delete(pd);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    // se usa en la gestión de paquetes
    @DeleteMapping(path = "/{codDominio}")
    public void delete(@PathVariable Long codDominio) {
        try {
            PaqueteDominioMKDTO pd = new PaqueteDominioMKDTO();
            pd.setDominio(codDominio);
            paqueteDominioMKBusiness.delete(pd);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/search")
    public List<PaqueteDominioMKDTO> search(@RequestBody PaqueteDominioMKDTO dto) {
        try {
            return paqueteDominioMKBusiness.find(dto);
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
