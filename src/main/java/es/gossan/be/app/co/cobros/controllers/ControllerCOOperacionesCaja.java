package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cajas.business.IOperacionesCajaCOBusiness;
import es.gossan.be.app.co.cajas.mapper.OperacionesCajaCOMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.OperacionesCajaCODTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/co/operaciones-caja")
public class ControllerCOOperacionesCaja extends BasicController<OperacionesCajaCODTO, OperacionesCajaCOMapper, IOperacionesCajaCOBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCOCabecerasCaja.class);

    @Autowired
    @Override
    protected void setBusiness(IOperacionesCajaCOBusiness operacionesCajaCOBusiness) {
        super.setBusiness(operacionesCajaCOBusiness);
    }

    @Override
    protected OperacionesCajaCODTO getObjectFor(Long id) {
        return new OperacionesCajaCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/calcularTotalEnCaja", method = RequestMethod.POST)
    public double calcularTotalEnCaja(@RequestBody OperacionesCajaCODTO dto) {
        try {
            return getBusiness().calcularTotalEnCaja(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
