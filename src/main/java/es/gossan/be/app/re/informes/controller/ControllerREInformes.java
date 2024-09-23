package es.gossan.be.app.re.informes.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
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

import es.gossan.kernel.app.re.informes.business.IInformesREBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_INFORMES)
public class ControllerREInformes {

    private static Logger logger = LoggerFactory.getLogger(ControllerREInformes.class);

    @Autowired
    private IInformesREBusiness informeREBusiness;

    public ControllerREInformes() {
        // No hacemos nada
    }

    @GetMapping(path = "/")
    public List<InformesREDTO> obtenerTodos() {

        List<InformesREDTO> list = null;
        try {
            list = informeREBusiness.findAll(null);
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

    @PostMapping(path = "/search-id")
    public InformesREDTO obtenerPorID(@RequestBody InformesREDTO dto) {
        try {
            if (dto == null || StringUtils.isBlank(dto.getFichero())) {
                throw new BadRequestException();
            }
            return informeREBusiness.findById(dto);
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
    public List<InformesREDTO> search(@RequestBody InformesREDTO dto) {
        try {
            return informeREBusiness.find(dto);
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
    public InformesREDTO create(@RequestBody InformesREDTO newParam) {
        try {
            return informeREBusiness.create(newParam);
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
    public InformesREDTO update(@RequestBody InformesREDTO modifyParam) {

        try {
            return informeREBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /*
     * Establezco el parametro del fichero como {fichero:.+} para que nos devuelva también la extensión del fichero
     */
    @DeleteMapping(path = "/{fichero:.+}")
    public void delete(@PathVariable String fichero) {
        try {
            informeREBusiness.delete(informeREBusiness.findById(new InformesREDTO(fichero, null)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/anadirPermiso")
    public void anadirPermiso(@RequestBody InformesREDTO dto) {
        try {
            informeREBusiness.anadirPermiso(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/eliminarPermiso")
    public void eliminarPermiso(@RequestBody InformesREDTO dto) {
        try {
            informeREBusiness.eliminarPermiso(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/listarPermisos")
    public List<String> listarPermisos() {
        try {
            return informeREBusiness.listarPermisos();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
