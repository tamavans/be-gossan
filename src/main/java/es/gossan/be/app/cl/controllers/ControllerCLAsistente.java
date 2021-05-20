package es.gossan.be.app.cl.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cl.business.IAsistenteCLBusiness;
import es.gossan.be.app.cl.mapper.AsistenteCLMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/cl/asistente")
public class ControllerCLAsistente extends BasicController<AsistenteCLDTO, AsistenteCLMapper, IAsistenteCLBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCLAsistente.class);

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

    @RequestMapping(path = "/actualizarPantallaInicio", method = RequestMethod.PUT)
    public void actualizarPantallaInicio(@RequestBody AsistenteCLDTO dto) {
        try {
            getBusiness().actualizarPantallaInicio(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
