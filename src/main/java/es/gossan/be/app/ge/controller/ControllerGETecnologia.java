package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ge.data.business.ITecnologiaGEBusiness;
import es.gossan.kernel.app.ge.data.mapper.TecnologiaGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.TecnologiaGEDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TECNOLOGIA)
public class ControllerGETecnologia extends BasicController<TecnologiaGEDTO, TecnologiaGEMapper, ITecnologiaGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGETecnologia.class);

    @Autowired
    @Override
    protected void setBusiness(ITecnologiaGEBusiness tecnologiaGEBusiness) {
        super.setBusiness(tecnologiaGEBusiness);
    }

    @Override
    protected TecnologiaGEDTO getObjectFor(Long id) {
        return new TecnologiaGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
