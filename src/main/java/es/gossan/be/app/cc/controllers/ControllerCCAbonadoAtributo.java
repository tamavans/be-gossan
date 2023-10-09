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

import es.gossan.be.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO)
public class ControllerCCAbonadoAtributo {

    private Logger logger = Logger.getLogger(ControllerCCAbonadoAtributo.class);

    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<AbonadoAtributoCCDTO> obtenerTodos() {

        List<AbonadoAtributoCCDTO> list = null;
        try {
            list = abonadoAtributoCCBusiness.findAll(null);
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

    @RequestMapping(path = "/{codAbonado}/{codAtributo}", method = RequestMethod.GET)
    public AbonadoAtributoCCDTO obtenerPorID(@PathVariable Long codAbonado, @PathVariable Long codAtributo) {
        return obtenerPorID(codAbonado, codAtributo, null);
    }

    @RequestMapping(path = "/{codAbonado}/{codAtributo}/{codSec}", method = RequestMethod.GET)
    public AbonadoAtributoCCDTO obtenerPorID(@PathVariable Long codAbonado, @PathVariable Long codAtributo, @PathVariable Long codSec) {
        try {
            return abonadoAtributoCCBusiness.findById(new AbonadoAtributoCCDTO(codAbonado, codAtributo, codSec, null, null));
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
    public List<AbonadoAtributoCCDTO> search(@RequestBody AbonadoAtributoCCDTO dto) {
        try {
            return abonadoAtributoCCBusiness.find(dto);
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
    public AbonadoAtributoCCDTO create(@RequestBody AbonadoAtributoCCDTO newParam) {
        try {
            return abonadoAtributoCCBusiness.create(newParam);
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
    public AbonadoAtributoCCDTO update(@RequestBody AbonadoAtributoCCDTO modifyParam) {

        try {
            return abonadoAtributoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codAbonado}/{codAtributo}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codAbonado, @PathVariable Long codAtributo) {
        try {
            abonadoAtributoCCBusiness.delete(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(codAtributo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/persistir", method = RequestMethod.POST)
    public AbonadoAtributoCCDTO persistir(@RequestBody AbonadoAtributoCCDTO dto) {
        try {
            return abonadoAtributoCCBusiness.persistir(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerAtributosAbonado/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(@PathVariable long codAbonado) {
        try {
            return abonadoAtributoCCBusiness.obtenerAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerHistoricoAtributosAbonado/{codAbonado}/{codAtributo}", method = RequestMethod.GET)
    public List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(@PathVariable long codAbonado, @PathVariable long codAtributo) {
        try {
            return abonadoAtributoCCBusiness
                    .obtenerHistoricoAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(codAtributo)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
