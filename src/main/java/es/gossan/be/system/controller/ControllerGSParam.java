package es.gossan.be.system.controller;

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

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.config.factories.CacheGSParamFactory;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_GSPARAM)
public class ControllerGSParam {

    private static Logger logger = LoggerFactory.getLogger(ControllerGSParam.class);

    @Autowired(required = true)
    private IParamGSBusiness paramGSBusiness;
    @Autowired(required = true)
    private CacheGSParamFactory cacheGSParamFactory;

    public ControllerGSParam() {
        // No hacemos nada
    }

    @GetMapping(path = "/")
    public List<ParamGSDTO> obtenerTodos() {

        List<ParamGSDTO> list = null;
        try {
            list = paramGSBusiness.findAll(null);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/{id}")
    public ParamGSDTO obtenerPorID(@PathVariable String id) {
        try {
            return paramGSBusiness.obtenerParametro(id);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public ParamGSDTO create(@RequestBody ParamGSDTO newParam) {
        try {
            return paramGSBusiness.create(newParam);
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
    public ParamGSDTO update(@RequestBody ParamGSDTO modifyParam) {

        try {
            return paramGSBusiness.modify(modifyParam);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable String id) {
        try {
            ParamGSDTO p = new ParamGSDTO();
            p.setKey(id);
            paramGSBusiness.delete(p);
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
    public List<ParamGSDTO> search(@RequestBody ParamGSDTO dto) {
        try {
            return paramGSBusiness.find(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/refresh")
    public void refresh() {
        try {
            cacheGSParamFactory.refresh();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
