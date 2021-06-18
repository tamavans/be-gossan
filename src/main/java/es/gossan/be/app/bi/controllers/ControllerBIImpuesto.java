package es.gossan.be.app.bi.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IImpuestoBIBusiness;
import es.gossan.be.app.bi.facturacion.mapper.ImpuestoBIMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_IMPUESTO)
public class ControllerBIImpuesto extends BasicController<ImpuestoBIDTO, ImpuestoBIMapper, IImpuestoBIBusiness> {

    private static Logger logger = Logger.getLogger(ControllerBIImpuesto.class);

    @Autowired
    @Override
    protected void setBusiness(IImpuestoBIBusiness impuestoBIBusiness) {
        super.setBusiness(impuestoBIBusiness);
    }

    @Override
    protected ImpuestoBIDTO getObjectFor(Long id) {
        return new ImpuestoBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/obtenerImpuestoServicio/{codServicio}/{catImpositiva}", method = RequestMethod.GET)
    public Double obtenerImpuestoServicio(@PathVariable Long codServicio, @PathVariable Long catImpositiva) {
        try {
            ImpuestoBIDTO dto = new ImpuestoBIDTO();
            dto.setCodCatImpositiva(catImpositiva);
            dto.setCodServicio(codServicio);
            return getBusiness().obtenerImpuestoServicio(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }

    }
}
