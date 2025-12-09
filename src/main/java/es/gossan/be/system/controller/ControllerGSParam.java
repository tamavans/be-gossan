package es.gossan.be.system.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.helpers.core.utils.CacheUtil;
import es.gossan.kernel.config.factories.CacheGSParamFactory;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_GSPARAM)
public class ControllerGSParam {// No es posible heredar de BasicController, en los métodos obtenerPorID y delete el tipo de datos del parámetro es un
                                // String en lugar de un Long.

    private static Logger logger = LoggerFactory.getLogger(ControllerGSParam.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private CacheGSParamFactory cacheGSParamFactory;
    @Autowired
    private IUtilsMessages utilsMessages;

    @GetMapping(path = "/")
    public List<ParamGSDTO> obtenerTodos() {
        try {
            return paramGSBusiness.findAll(null);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{id}")
    public ParamGSDTO obtenerPorID(@PathVariable String id) {
        try {
            return paramGSBusiness.obtenerParametro(id);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/")
    public ParamGSDTO create(@RequestBody ParamGSDTO newParam) {
        try {
            return paramGSBusiness.create(newParam);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/")
    public ParamGSDTO update(@RequestBody ParamGSDTO modifyParam) {
        try {
            return paramGSBusiness.modify(modifyParam);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable String id) {
        try {
            ParamGSDTO p = new ParamGSDTO();
            p.setKey(id);
            paramGSBusiness.delete(p);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search")
    public List<ParamGSDTO> search(@RequestBody ParamGSDTO dto) {
        try {
            return paramGSBusiness.find(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/refresh")
    public void refresh() {
        try {
            cacheGSParamFactory.refresh();
            CacheUtil.service.clear();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
