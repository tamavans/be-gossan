package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.IAbonadoConsumoMinimoCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO)
public class ControllerCCAbonadoConsumoMinimo {

    private static Logger logger = Logger.getLogger(ControllerCCAbonadoConsumoMinimo.class);

    @Autowired
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<AbonadoConsumoMinimoCCDTO> obtenerTodos() {

        List<AbonadoConsumoMinimoCCDTO> list = null;
        try {
            list = abonadoConsumoMinimoCCBusiness.findAll(null);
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

    @RequestMapping(path = "/{codCliente}/{codAbonado}/{codSec}", method = RequestMethod.GET)
    public AbonadoConsumoMinimoCCDTO obtenerPorID(@PathVariable Long codCliente, @PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodSec(codSec);
            return abonadoConsumoMinimoCCBusiness.findById(dto);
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
    public List<AbonadoConsumoMinimoCCDTO> search(@RequestBody AbonadoConsumoMinimoCCDTO dto) {
        try {
            return abonadoConsumoMinimoCCBusiness.find(dto);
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
    public AbonadoConsumoMinimoCCDTO create(@RequestBody AbonadoConsumoMinimoCCDTO newParam) {
        try {
            return abonadoConsumoMinimoCCBusiness.create(newParam);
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
    public AbonadoConsumoMinimoCCDTO update(@RequestBody AbonadoConsumoMinimoCCDTO modifyParam) {

        try {
            return abonadoConsumoMinimoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codCliente}/{codAbonado}/{codSec}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codCliente, @PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodSec(codSec);
            abonadoConsumoMinimoCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerVigente/{codCliente}/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadoConsumoMinimoCCDTO> obtenerVigente(@PathVariable Long codCliente, @PathVariable Long codAbonado) {

        List<AbonadoConsumoMinimoCCDTO> list = null;
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            list = abonadoConsumoMinimoCCBusiness.obtenerVigente(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

}
