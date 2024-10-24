package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cajas.business.ICajasUsuariosCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.CajasUsuariosCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CAJAUSUARIO)
public class ControllerCOCajaUsuario extends BasicController<CajasUsuariosCODTO, CajasUsuariosCOMapper, ICajasUsuariosCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCajaUsuario.class);

    @Override
    @Autowired
    public void setBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        super.setBusiness(cajasUsuariosCOBusiness);
    }

    @Override
    protected CajasUsuariosCODTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<CajasUsuariosCODTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CajasUsuariosCODTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // create

    @ApiIgnore
    @Override
    public CajasUsuariosCODTO update(CajasUsuariosCODTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    // delete

    @ApiIgnore
    @Override
    public CajasUsuariosCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}
