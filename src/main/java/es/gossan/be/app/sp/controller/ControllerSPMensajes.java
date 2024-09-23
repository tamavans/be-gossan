package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.MensajesSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.data.business.IMensajesSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.MensajesSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_MENSAJES)
public class ControllerSPMensajes extends BasicController<MensajesSPDTO, MensajesSPMapper, IMensajesSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPMensajes.class);

    @Override
    @Autowired
    public void setBusiness(IMensajesSPBusiness mensajesSPBusiness) {
        super.setBusiness(mensajesSPBusiness);
    }

    @Override
    protected MensajesSPDTO getObjectFor(Long id) {
        return new MensajesSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
