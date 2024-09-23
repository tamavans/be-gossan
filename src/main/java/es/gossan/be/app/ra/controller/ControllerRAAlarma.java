package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.ra.alarmas.mapper.AlarmasRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_ALARMA)
public class ControllerRAAlarma extends BasicController<AlarmasRADTO, AlarmasRAMapper, IAlarmasRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAAlarma.class);

    @Autowired
    @Override
    protected void setBusiness(IAlarmasRABusiness alarmasRABusiness) {
        super.setBusiness(alarmasRABusiness);
    }

    @Override
    protected AlarmasRADTO getObjectFor(Long id) {
        return new AlarmasRADTO().addId(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerAlarmasSMS/{codCliente}")
    public List<AlarmasRADTO> obtenerAlarmasSMS(@PathVariable long codCliente) {
        try {
            AlarmasRADTO dto = new AlarmasRADTO();
            dto.setCliente(new ClienteCCDTO(codCliente));
            return getBusiness().obtenerAlarmasSMS(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerAvisosPendientes")
    public List<AlarmasRADTO> obtenerAvisosPendientes() {
        try {
            return getBusiness().obtenerAvisosPendientes();
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/marcarEjecutada")
    public void updateProcesoEnvioAlarmaCliente(@RequestBody AlarmasRADTO dto) {
        try {
            getBusiness().updateProcesoEnvioAlarmaCliente(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
