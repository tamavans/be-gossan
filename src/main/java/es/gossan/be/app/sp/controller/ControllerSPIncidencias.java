package es.gossan.be.app.sp.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasSPBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIAS)
public class ControllerSPIncidencias {

    private static Logger logger = Logger.getLogger(ControllerSPIncidencias.class);

    @Autowired
    private IIncidenciasSPBusiness incidenciasSPBusiness;

    /**
     * @deprecated Todas las operaciones sobre las incidencia se debe de realizar a través de controller-sp-incidencias-pasos
     */
    @Deprecated // Se establece el 13/03/2023
    @GetMapping(path = "/tieneIncidencias/{codCliente}")
    public Long tieneIncidencias(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return incidenciasSPBusiness.tieneIncidencias(incidencia);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    /**
     * @deprecated Todas las operaciones sobre las incidencia se debe de realizar a través de controller-sp-incidencias-pasos
     */
    @Deprecated // Se establece el 13/03/2023
    @GetMapping(path = "/tieneIncidenciasPendientes/{codCliente}")
    public Long tieneIncidenciasPendientes(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return incidenciasSPBusiness.tieneIncidenciasPendientes(incidencia);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
