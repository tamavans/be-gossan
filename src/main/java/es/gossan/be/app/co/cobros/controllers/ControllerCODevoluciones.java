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
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/devoluciones")
public class ControllerCODevoluciones {

    private static Logger logger = Logger.getLogger(ControllerCODevoluciones.class);

    @Autowired
    private IProcessDevolucionesBancariasBusiness iProcessDevolucionesBancariasBusiness;

    @PostMapping(path = "/devolver")
    public List<ErroresRecepcionCSBDTO> devolver(@RequestBody List<GenCSBSEPADTO> listaGenCSB) {

        logger.info(String.format("Devolución SEPA [ %s ] Inicio", String.valueOf(Thread.currentThread().getId())));
        logger.info(String.format("List<GenCSBSEPADTO> size [ %s ]", String.valueOf((listaGenCSB != null) ? listaGenCSB.size() : 0)));

        List<ErroresRecepcionCSBDTO> listadoErrores = null;

        try {

            if (listaGenCSB == null || listaGenCSB.isEmpty())
                return Collections.emptyList();

            for (GenCSBSEPADTO dto : listaGenCSB) {
                tracear(dto);
                listadoErrores = iProcessDevolucionesBancariasBusiness.loadFromFile(dto);
            }

        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }

        logger.info(String.format("Devolución SEPA [ %s ] Fin", String.valueOf(Thread.currentThread().getId())));

        return listadoErrores;

    }

    private void tracear(GenCSBSEPADTO dto) {
        logger.info(String.format("fechaDevolucion [ %s ]", dto.getFechaDevolucion()));
        logger.info(String.format("is [ %s ]", dto.getIs() == null ? "vacío" : "contiene valor"));
        logger.info(String.format("fileName  [ %s ]", dto.getFileName()));
        TipoFicheroDevolucion tipoFichero = TipoFicheroDevolucion.fromValue(dto.getTipoFichero());
        logger.info(String.format("tipoFichero [ %s ]", tipoFichero != null ? tipoFichero.name() : "tipoFichero no reconocido"));
        logger.info(String.format("validarCodigoRemesa [ %s ]", String.valueOf(dto.getValidarCodigoRemesa())));
        logger.info(String.format("validarReferenciaSEPA [ %s ]", String.valueOf(dto.getValidarReferenciaSEPA())));
    }
}
