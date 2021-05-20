package es.gossan.be.app.sp.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasSPBusiness;
import es.gossan.be.app.sp.incidencias.mapper.IncidenciasSPMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/sp/incidencia")
public class ControllerSPIncidencias extends BasicController<IncidenciasSPDTO, IncidenciasSPMapper, IIncidenciasSPBusiness> {

    private static Logger logger = Logger.getLogger(ControllerSPIncidencias.class);

    @Override
    @Autowired
    public void setBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        super.setBusiness(incidenciasSPBusiness);
    }

    @Override
    protected IncidenciasSPDTO getObjectFor(Long id) {
        return new IncidenciasSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/tieneIncidencias/{codCliente}", method = RequestMethod.GET)
    public Long tieneIncidencias(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return getBusiness().tieneIncidencias(incidencia);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/tieneIncidenciasPendientes/{codCliente}", method = RequestMethod.GET)
    public Long tieneIncidenciasPendientes(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return getBusiness().tieneIncidenciasPendientes(incidencia);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
