package es.gossan.be.app.co.cobros.controllers;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.kernel.app.co.cobros.business.IProcessDevolucionesBancariasBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/devoluciones")
public class ControllerCODevoluciones {

    private static Logger logger = LoggerFactory.getLogger(ControllerCODevoluciones.class);

    @Autowired
    private IProcessDevolucionesBancariasBusiness iProcessDevolucionesBancariasBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping(path = "/devolver")
    public List<ErroresRecepcionCSBDTO> devolver(@RequestBody List<GenCSBSEPADTO> listaGenCSB) {

        logger.info("Devolución SEPA [ {} ] Inicio", Thread.currentThread().getId());
        logger.info("List<GenCSBSEPADTO> size [ {} ]", (listaGenCSB != null) ? listaGenCSB.size() : 0);

        List<DevolucionDTO> devoluciones = null;
        List<ErroresRecepcionCSBDTO> listadoErrores = null;

        try {

            if (listaGenCSB == null || listaGenCSB.isEmpty())
                return Collections.emptyList();

            for (GenCSBSEPADTO dto : listaGenCSB) {
                tracear(dto);
                devoluciones = iProcessDevolucionesBancariasBusiness.leerDevoucionesDesdeArchivo(dto);
                listadoErrores = iProcessDevolucionesBancariasBusiness.validarDevoluciones(devoluciones, dto);
            }

        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }

        logger.info("Devolución SEPA [ {} ] Fin", Thread.currentThread().getId());

        return listadoErrores;
    }

    private void tracear(GenCSBSEPADTO dto) {
        logger.info("fechaDevolucion [ {} ]", dto.getFechaDevolucion());
        logger.info("is [ {} ]", dto.getIs() == null ? "vacío" : "contiene valor");
        logger.info("fileName  [ {} ]", dto.getFileName());
        TipoFicheroDevolucion tipoFichero = TipoFicheroDevolucion.fromValue(dto.getTipoFichero());
        logger.info("tipoFichero [ {} ]", tipoFichero != null ? tipoFichero.name() : "tipoFichero no reconocido");
        logger.info("validarCodigoRemesa [ {} ]", dto.getValidarCodigoRemesa());
        logger.info("validarReferenciaSEPA [ {} ]", dto.getValidarReferenciaSEPA());
    }
}
