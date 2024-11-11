package es.gossan.be.app.ge.controller;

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
import es.gossan.common.dto.app.ge.BancosGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.data.business.IBancosGEBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_BANCOS)
public class ControllerGEBancos { // No es posible heredar de BasicController, en los métodos obtenerPorID y delete el tipo de datos del parámetro es
                                  // un String en lugar de un Long.

    private static Logger logger = LoggerFactory.getLogger(ControllerGEBancos.class);

    @Autowired
    private IBancosGEBusiness bancosGEBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @GetMapping(path = "/")
    public List<BancosGEDTO> obtenerTodos() {
        try {
            return bancosGEBusiness.findAll(null);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{id}")
    public BancosGEDTO obtenerPorID(@PathVariable String id) {
        try {
            BancosGEDTO bancos = new BancosGEDTO();
            bancos.setCodBanco(id);
            return bancosGEBusiness.findById(bancos);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search")
    public List<BancosGEDTO> search(@RequestBody BancosGEDTO dto) {
        try {
            return bancosGEBusiness.find(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/")
    public BancosGEDTO create(@RequestBody BancosGEDTO newParam) {
        try {
            return bancosGEBusiness.create(newParam);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/")
    public BancosGEDTO update(@RequestBody BancosGEDTO modifyParam) {
        try {
            return bancosGEBusiness.modify(modifyParam);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable String id) {
        try {
            BancosGEDTO banco = new BancosGEDTO();
            banco.setCodBanco(id);
            bancosGEBusiness.delete(banco);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
