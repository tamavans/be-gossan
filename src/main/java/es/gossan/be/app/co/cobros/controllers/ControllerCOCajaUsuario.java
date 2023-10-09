package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cajas.business.ICajasUsuariosCOBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/co/caja-usuario")
public class ControllerCOCajaUsuario {

    private static final Logger logger = Logger.getLogger(ControllerCOCajaUsuario.class);

    @Autowired
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<CajasUsuariosCODTO> search(@RequestBody CajasUsuariosCODTO dto) {
        try {
            return cajasUsuariosCOBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public CajasUsuariosCODTO create(@RequestBody CajasUsuariosCODTO newParam) {
        try {
            return cajasUsuariosCOBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.DELETE)
    public void delete(@RequestBody CajasUsuariosCODTO dto) {
        try {
            cajasUsuariosCOBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
