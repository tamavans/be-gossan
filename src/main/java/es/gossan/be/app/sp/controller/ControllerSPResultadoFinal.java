package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.ResultadoFinalSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IResultadoFinalSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.ResultadoFinalSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_RESULTADOFINAL)
public class ControllerSPResultadoFinal extends BasicController<ResultadoFinalSPDTO, ResultadoFinalSPMapper, IResultadoFinalSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPResultadoFinal.class);

    @Override
    @Autowired
    public void setBusiness(IResultadoFinalSPBusiness resultadoFinalSPBusiness) {
        super.setBusiness(resultadoFinalSPBusiness);
    }

    @Override
    protected ResultadoFinalSPDTO getObjectFor(Long id) {
        return new ResultadoFinalSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
