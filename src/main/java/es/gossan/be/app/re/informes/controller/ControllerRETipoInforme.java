package es.gossan.be.app.re.informes.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.re.informes.TipoInformeREDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.re.informes.business.ITipoInformeREBusiness;
import es.gossan.kernel.app.re.informes.mapper.TipoInformeREMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_TIPOINFORME)
public class ControllerRETipoInforme extends BasicController<TipoInformeREDTO, TipoInformeREMapper, ITipoInformeREBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRETipoInforme.class);

    @Override
    @Autowired
    public void setBusiness(ITipoInformeREBusiness tipoInformeREBusiness) {
        super.setBusiness(tipoInformeREBusiness);
    }

    @Override
    protected TipoInformeREDTO getObjectFor(Long id) {
        return new TipoInformeREDTO(id, null);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
