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

import es.gossan.be.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_DIRECCIONCLIENTE)
public class ControllerCCDireccionCliente {

    private Logger logger = Logger.getLogger(ControllerCCDireccionCliente.class);

    @Autowired
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<DireccionClienteCCDTO> search(@RequestBody DireccionClienteCCDTO dto) {
        try {
            return direccionClienteCCBusiness.find(dto);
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
    public DireccionClienteCCDTO create(@RequestBody DireccionClienteCCDTO newParam) {
        try {
            return direccionClienteCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codCliente}/{codDireccion}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codCliente, @PathVariable Long codDireccion) {
        try {
            direccionClienteCCBusiness.delete(new DireccionClienteCCDTO(new ClienteCCDTO(codCliente), new DireccionCCDTO(codDireccion)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/existeDireccion", method = RequestMethod.POST)
    public List<Long> existeDireccion(@RequestBody DireccionClienteCCDTO dto) {
        try {
            return direccionClienteCCBusiness.existeDireccion(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
