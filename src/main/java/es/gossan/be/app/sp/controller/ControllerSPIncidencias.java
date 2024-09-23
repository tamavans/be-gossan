package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasSPBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIAS)
public class ControllerSPIncidencias {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPIncidencias.class);

    @Autowired
    private IIncidenciasSPBusiness incidenciasSPBusiness;

    @GetMapping(path = "/tieneIncidencias/{codCliente}")
    public Long tieneIncidencias(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return incidenciasSPBusiness.tieneIncidencias(incidencia);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/tieneIncidenciasPendientes/{codCliente}")
    public Long tieneIncidenciasPendientes(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return incidenciasSPBusiness.tieneIncidenciasPendientes(incidencia);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
