package es.gossan.be.app.co.cobros.controllers;

import java.util.Collections;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.IProcessDevolucionesBancariasBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/devoluciones")
public class ControllerCODevoluciones {

    private static Logger logger = Logger.getLogger(ControllerCODevoluciones.class);

    @Autowired
    private IProcessDevolucionesBancariasBusiness iProcessDevolucionesBancariasBusiness;

    @PostMapping(path = "/devolver")
    public List<ErroresRecepcionCSBDTO> devolver(@RequestBody List<GenCSBSEPADTO> listaGenCSB) {

        List<ErroresRecepcionCSBDTO> listadoErrores = null;

        try {

            if (listaGenCSB == null || listaGenCSB.isEmpty())
                return Collections.emptyList();

            for (GenCSBSEPADTO dto : listaGenCSB)
                listadoErrores = iProcessDevolucionesBancariasBusiness.loadFromFile(dto);

        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }

        return listadoErrores;

    }
}
