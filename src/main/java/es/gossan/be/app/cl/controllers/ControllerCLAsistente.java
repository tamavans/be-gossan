package es.gossan.be.app.cl.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cl.business.IAsistenteCLBusiness;
import es.gossan.kernel.app.cl.mapper.AsistenteCLMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CL.CONTROLLER_CL_ASISTENTE)
public class ControllerCLAsistente extends BasicController<AsistenteCLDTO, AsistenteCLMapper, IAsistenteCLBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCLAsistente.class);

    @Override
    @Autowired
    public void setBusiness(IAsistenteCLBusiness asistenteCLBusiness) {
        super.setBusiness(asistenteCLBusiness);
    }

    @Override
    protected AsistenteCLDTO getObjectFor(Long id) {
        return new AsistenteCLDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PutMapping(path = "/actualizarPantallaInicio")
    public void actualizarPantallaInicio(@RequestBody AsistenteCLDTO dto) {
        try {
            getBusiness().actualizarPantallaInicio(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
