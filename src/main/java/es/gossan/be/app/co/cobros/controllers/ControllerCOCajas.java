package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cajas.CajaCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cajas.business.ICajasCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.CajasCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CAJAS)
public class ControllerCOCajas extends BasicController<CajaCODTO, CajasCOMapper, ICajasCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCajas.class);

    @Autowired
    @Override
    protected void setBusiness(ICajasCOBusiness cajasCOBusiness) {
        super.setBusiness(cajasCOBusiness);
    }

    @Override
    protected CajaCODTO getObjectFor(Long id) {
        return new CajaCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/operacionesEnCurso/{id}")
    public boolean operacionesEnCurso(@PathVariable Long id) {
        try {
            return getBusiness().operacionesEnCurso(new CajaCODTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/cajaActiva")
    public CajaCODTO cajaActiva() {
        try {
            return getBusiness().cajaActiva();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/cajaActivaBloqueada")
    public boolean cajaActivaBloqueada() {
        try {
            CajaCODTO caja = getBusiness().cajaActiva();

            if (caja == null) {
                return false;
            } else {
                return getBusiness().estaBloqueada(caja.getId());
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/bloquearCajaActiva")
    public boolean bloquearCajaActiva() {
        try {
            CajaCODTO caja = getBusiness().cajaActiva();

            if (caja == null) {
                return false;
            } else {
                return getBusiness().bloquearCaja(caja.getId());
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/liberarCajaActiva")
    public void liberarCajaActiva() {
        try {
            CajaCODTO caja = getBusiness().cajaActiva();

            if (caja != null) {
                getBusiness().liberarCaja(caja.getId());
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
