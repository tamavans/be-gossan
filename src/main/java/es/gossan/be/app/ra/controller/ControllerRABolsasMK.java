package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IBolsasMKRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.BolsasMKRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_BOLSASMK)
public class ControllerRABolsasMK extends BasicController<BolsasMKRADTO, BolsasMKRAMapper, IBolsasMKRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRABolsasMK.class);

    @Override
    @Autowired
    public void setBusiness(IBolsasMKRABusiness bolsasMKRABusiness) {
        super.setBusiness(bolsasMKRABusiness);
    }

    @Override
    protected BolsasMKRADTO getObjectFor(Long id) {
        return new BolsasMKRADTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
