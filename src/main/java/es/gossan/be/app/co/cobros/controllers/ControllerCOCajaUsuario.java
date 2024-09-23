package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.co.cajas.business.ICajasUsuariosCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CAJAUSUARIO)
public class ControllerCOCajaUsuario {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCajaUsuario.class);

    @Autowired
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    @PostMapping(path = "/search")
    public List<CajasUsuariosCODTO> search(@RequestBody CajasUsuariosCODTO dto) {
        try {
            return cajasUsuariosCOBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public CajasUsuariosCODTO create(@RequestBody CajasUsuariosCODTO newParam) {
        try {
            return cajasUsuariosCOBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/")
    public void delete(@RequestBody CajasUsuariosCODTO dto) {
        try {
            cajasUsuariosCOBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
