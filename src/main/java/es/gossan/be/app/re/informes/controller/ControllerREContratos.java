package es.gossan.be.app.re.informes.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.re.informes.business.IContratoREBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.re.informes.ContratoREDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_CONTRATOS)
public class ControllerREContratos {

    private static final Logger logger = Logger.getLogger(ControllerREContratos.class);
    @Autowired
    private IContratoREBusiness contratoREBusiness;

    public ControllerREContratos() {
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public StreamDTO imprimeContrato(@RequestBody ContratoREDTO dto) {
        try {
            return contratoREBusiness.imprimeContrato(dto);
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
