package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.OperacionesCajaCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cajas.business.IOperacionesCajaCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.OperacionesCajaCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA)
public class ControllerCOOperacionesCaja extends BasicController<OperacionesCajaCODTO, OperacionesCajaCOMapper, IOperacionesCajaCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOOperacionesCaja.class);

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

    @PostMapping(path = "/calcularTotalEnCaja")
    public double calcularTotalEnCaja(@RequestBody OperacionesCajaCODTO dto) {
        try {
            return getBusiness().calcularTotalEnCaja(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
