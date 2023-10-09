package es.gossan.be.app.re.informes.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.re.informes.business.IInformesREBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.re.informes.InformesREDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/re/informe")
public class ControllerREInformes {

    private static Logger logger = Logger.getLogger(ControllerREInformes.class);

    @Autowired
    private IInformesREBusiness informeREBusiness;

    public ControllerREInformes() {
    }

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<InformesREDTO> obtenerTodos() {

        List<InformesREDTO> list = null;
        try {
            list = informeREBusiness.findAll(null);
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

    @RequestMapping(path = "/search-id", method = RequestMethod.POST)
    public InformesREDTO obtenerPorID(@RequestBody InformesREDTO dto) {
        try {
            if (dto == null || StringUtils.isBlank(dto.getFichero())) {
                throw new BadRequestException();
            }
            return informeREBusiness.findById(dto);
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
    public List<InformesREDTO> search(@RequestBody InformesREDTO dto) {
        try {
            return informeREBusiness.find(dto);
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
    public InformesREDTO create(@RequestBody InformesREDTO newParam) {
        try {
            return informeREBusiness.create(newParam);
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
    public InformesREDTO update(@RequestBody InformesREDTO modifyParam) {

        try {
            return informeREBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    /*
     * Establezco el parametro del fichero como {fichero:.+} para que nos devuelva también la extensión del fichero
     */
    @RequestMapping(path = "/{fichero:.+}", method = RequestMethod.DELETE)
    public void delete(@PathVariable String fichero) {
        try {
            informeREBusiness.delete(informeREBusiness.findById(new InformesREDTO(fichero, null)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/anadirPermiso", method = RequestMethod.POST)
    public void anadirPermiso(@RequestBody InformesREDTO dto) {
        try {
            informeREBusiness.anadirPermiso(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/eliminarPermiso", method = RequestMethod.DELETE)
    public void eliminarPermiso(@RequestBody InformesREDTO dto) {
        try {
            informeREBusiness.eliminarPermiso(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/listarPermisos", method = RequestMethod.GET)
    public List<String> listarPermisos() {
        try {
            return informeREBusiness.listarPermisos();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
