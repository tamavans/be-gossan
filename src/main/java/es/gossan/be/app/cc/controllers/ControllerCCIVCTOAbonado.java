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

import es.gossan.kernel.app.cc.almacen.business.IIVCTOAbonadoCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVCTOABONADO)
public class ControllerCCIVCTOAbonado {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVCTOAbonado.class);

    @Autowired
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;

    @GetMapping(path = "/{cto}/{puerto}")
    public IVCTOAbonadoCCDTO obtenerPorID(@PathVariable Long cto, @PathVariable Integer puerto) {
        try {
            IVCTOAbonadoCCDTO dto = new IVCTOAbonadoCCDTO();
            dto.setCto(new IVCTOCCDTO(cto));
            dto.setPuerto(puerto);
            return ivCTOAbonadoCCBusiness.findById(dto);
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
    public List<IVCTOAbonadoCCDTO> search(@RequestBody IVCTOAbonadoCCDTO dto) {
        try {
            return ivCTOAbonadoCCBusiness.find(dto);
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
    public IVCTOAbonadoCCDTO create(@RequestBody IVCTOAbonadoCCDTO newParam) {
        try {
            return ivCTOAbonadoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/saveAll")
    public void create(@RequestBody List<IVCTOAbonadoCCDTO> newParam) {
        try {
            ivCTOAbonadoCCBusiness.saveAll(newParam);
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
    public IVCTOAbonadoCCDTO update(@RequestBody IVCTOAbonadoCCDTO modifyParam) {

        try {
            return ivCTOAbonadoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{cto}/{puerto}")
    public void delete(@PathVariable Long cto, @PathVariable Integer puerto) {
        try {
            IVCTOAbonadoCCDTO dto = new IVCTOAbonadoCCDTO();
            dto.setCto(new IVCTOCCDTO(cto));
            dto.setPuerto(puerto);
            ivCTOAbonadoCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
