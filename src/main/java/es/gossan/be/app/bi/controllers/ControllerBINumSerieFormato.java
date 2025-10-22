package es.gossan.be.app.bi.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.model.bi.facturacion.NumSerieFormatoBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieFormatoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.NumSerieFormatoBIMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO)
public class ControllerBINumSerieFormato extends BasicController<NumSerieFormatoBIDTO, NumSerieFormatoBIMapper, INumSerieFormatoBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBINumSerieFormato.class);

    @Override
    @Autowired
    public void setBusiness(INumSerieFormatoBIBusiness numSerieFormatoBIBusiness) {
        super.setBusiness(numSerieFormatoBIBusiness);
    }

    @Override
    protected NumSerieFormatoBIDTO getObjectFor(Long id) {
        return new NumSerieFormatoBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
