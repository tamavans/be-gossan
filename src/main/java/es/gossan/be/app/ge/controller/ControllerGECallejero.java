package es.gossan.be.app.ge.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.direccion.CallejeroCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.ICallejeroCCBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_CALLEJERO)
public class ControllerGECallejero {// No es posible heredar de BasicController, en el métodos obtenerPorID el tipo de datos del parámetro
                                    // es un String en lugar de un Long.

    private static Logger logger = LoggerFactory.getLogger(ControllerGECallejero.class);

    @Autowired
    private ICallejeroCCBusiness callejeroCCBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @GetMapping(path = "/")
    public List<CallejeroCCDTO> obtenerTodos() {
        try {
            return callejeroCCBusiness.findAll(null);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{id}")
    public CallejeroCCDTO obtenerPorID(@PathVariable String id) {
        try {
            return callejeroCCBusiness.findById(new CallejeroCCDTO(id));
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search")
    public List<CallejeroCCDTO> search(@RequestBody CallejeroCCDTO dto) {
        try {
            return callejeroCCBusiness.find(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
