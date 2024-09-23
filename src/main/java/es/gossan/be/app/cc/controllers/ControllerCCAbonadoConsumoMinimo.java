package es.gossan.be.app.cc.controllers;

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

import es.gossan.kernel.app.cc.abonados.business.IAbonadoConsumoMinimoCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO)
public class ControllerCCAbonadoConsumoMinimo {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoConsumoMinimo.class);

    @Autowired
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;

    @GetMapping(path = "/")
    public List<AbonadoConsumoMinimoCCDTO> obtenerTodos() {

        List<AbonadoConsumoMinimoCCDTO> list = null;
        try {
            list = abonadoConsumoMinimoCCBusiness.findAll(null);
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

    @GetMapping(path = "/{codCliente}/{codAbonado}/{codSec}")
    public AbonadoConsumoMinimoCCDTO obtenerPorID(@PathVariable Long codCliente, @PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodSec(codSec);
            return abonadoConsumoMinimoCCBusiness.findById(dto);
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
    public List<AbonadoConsumoMinimoCCDTO> search(@RequestBody AbonadoConsumoMinimoCCDTO dto) {
        try {
            return abonadoConsumoMinimoCCBusiness.find(dto);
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
    public AbonadoConsumoMinimoCCDTO create(@RequestBody AbonadoConsumoMinimoCCDTO newParam) {
        try {
            return abonadoConsumoMinimoCCBusiness.create(newParam);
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
    public AbonadoConsumoMinimoCCDTO update(@RequestBody AbonadoConsumoMinimoCCDTO modifyParam) {

        try {
            return abonadoConsumoMinimoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codCliente}/{codAbonado}/{codSec}")
    public void delete(@PathVariable Long codCliente, @PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodSec(codSec);
            abonadoConsumoMinimoCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerVigente/{codCliente}/{codAbonado}")
    public List<AbonadoConsumoMinimoCCDTO> obtenerVigente(@PathVariable Long codCliente, @PathVariable Long codAbonado) {

        List<AbonadoConsumoMinimoCCDTO> list = null;
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            list = abonadoConsumoMinimoCCBusiness.obtenerVigente(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

}
