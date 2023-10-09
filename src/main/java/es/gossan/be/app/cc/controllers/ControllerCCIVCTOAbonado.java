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

import es.gossan.be.app.cc.almacen.business.IIVCTOAbonadoCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-cto-abonado")
public class ControllerCCIVCTOAbonado {

    private static Logger logger = Logger.getLogger(ControllerCCIVCTOAbonado.class);

    @Autowired
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;

    // @RequestMapping(path = "/", method = RequestMethod.GET)
    // public List<IVCTOAbonadoCCDTO> obtenerTodos() {
    //
    // List<IVCTOAbonadoCCDTO> list = null;
    // try {
    // list = ivCTOAbonadoCCBusiness.findAll(null);
    // } catch (RuleException re) {
    // throw new UnprocessableEntity(re.getMessage());
    // } catch (BusinessException ex) {
    // logger.error(ex.getMessage(), ex);
    // throw new InternalErrorException();
    // }
    // return list;
    // }

    @RequestMapping(path = "/{cto}/{puerto}", method = RequestMethod.GET)
    public IVCTOAbonadoCCDTO obtenerPorID(@PathVariable Long cto, @PathVariable Integer puerto) {
        try {
            IVCTOAbonadoCCDTO dto = new IVCTOAbonadoCCDTO();
            dto.setCto(new IVCTOCCDTO(cto));
            dto.setPuerto(puerto);
            return ivCTOAbonadoCCBusiness.findById(dto);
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
    public List<IVCTOAbonadoCCDTO> search(@RequestBody IVCTOAbonadoCCDTO dto) {
        try {
            return ivCTOAbonadoCCBusiness.find(dto);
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
    public IVCTOAbonadoCCDTO create(@RequestBody IVCTOAbonadoCCDTO newParam) {
        try {
            return ivCTOAbonadoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/saveAll", method = RequestMethod.POST)
    public void create(@RequestBody List<IVCTOAbonadoCCDTO> newParam) {
        try {
            ivCTOAbonadoCCBusiness.saveAll(newParam);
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
    public IVCTOAbonadoCCDTO update(@RequestBody IVCTOAbonadoCCDTO modifyParam) {

        try {
            return ivCTOAbonadoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{cto}/{puerto}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long cto, @PathVariable Integer puerto) {
        try {
            IVCTOAbonadoCCDTO dto = new IVCTOAbonadoCCDTO();
            dto.setCto(new IVCTOCCDTO(cto));
            dto.setPuerto(puerto);
            ivCTOAbonadoCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
