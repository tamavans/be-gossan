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

import es.gossan.be.app.cc.abonados.business.IAbonadoArticuloCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOARTICULO)
public class ControllerCCAbonadoArticulo {

    private Logger logger = Logger.getLogger(ControllerCCAbonadoArticulo.class);

    @Autowired
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<AbonadoArticuloCCDTO> obtenerTodos() {

        List<AbonadoArticuloCCDTO> list = null;
        try {
            list = abonadoArticuloCCBusiness.findAll(null);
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

    @RequestMapping(path = "/{codAbonado}/{codArticulo}/{codSec}", method = RequestMethod.GET)
    public AbonadoArticuloCCDTO obtenerPorID(@PathVariable Long codAbonado, @PathVariable Long codArticulo, @PathVariable Long codSec) {
        try {
            return abonadoArticuloCCBusiness.findById(new AbonadoArticuloCCDTO(codAbonado, codArticulo, codSec));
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
    public List<AbonadoArticuloCCDTO> search(@RequestBody AbonadoArticuloCCDTO dto) {
        try {
            return abonadoArticuloCCBusiness.find(dto);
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
    public AbonadoArticuloCCDTO create(@RequestBody AbonadoArticuloCCDTO newParam) {
        try {
            return abonadoArticuloCCBusiness.create(newParam);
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
    public AbonadoArticuloCCDTO update(@RequestBody AbonadoArticuloCCDTO modifyParam) {

        try {
            return abonadoArticuloCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codAbonado}/{codArticulo}/{codSec}", method = RequestMethod.DELETE)
    public void delete(@PathVariable long codAbonado, @PathVariable long codArticulo, @PathVariable long codSec) {
        try {
            abonadoArticuloCCBusiness.delete(new AbonadoArticuloCCDTO(codAbonado, codArticulo, codSec));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerMacClientes/{codCliente}", method = RequestMethod.GET)
    public List<AbonadoArticuloCCDTO> obtenerMacClientes(@PathVariable long codCliente) {

        List<AbonadoArticuloCCDTO> list = null;
        try {
            AbonadoArticuloCCDTO dto = new AbonadoArticuloCCDTO();
            dto.setAbonado(new AbonadosCCDTO());
            dto.getAbonado().setCliente(new ClienteCCDTO(codCliente));
            list = abonadoArticuloCCBusiness.obtenerMacClientes(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

    @RequestMapping(path = "/obtenerArticulosInstalados", method = RequestMethod.POST)
    public List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(@RequestBody AbonadoArticuloCCDTO dto) {
        try {
            return abonadoArticuloCCBusiness.obtenerArticulosInstalados(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
