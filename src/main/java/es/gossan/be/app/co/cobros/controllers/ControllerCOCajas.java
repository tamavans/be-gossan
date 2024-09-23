package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.co.cajas.business.ICajasCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.CajasCOMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CAJAS)
public class ControllerCOCajas extends BasicController<CajasCODTO, CajasCOMapper, ICajasCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCajas.class);

    @Autowired
    @Override
    protected void setBusiness(ICajasCOBusiness cajasCOBusiness) {
        super.setBusiness(cajasCOBusiness);
    }

    @Override
    protected CajasCODTO getObjectFor(Long id) {
        return new CajasCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/operacionesEnCurso/{id}")
    public boolean operacionesEnCurso(@PathVariable Long id) {
        try {
            return getBusiness().operacionesEnCurso(new CajasCODTO(id));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/cajaActiva")
    public CajasCODTO cajaActiva() {
        try {
            return getBusiness().cajaActiva();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/cajaActivaBloqueada")
    public boolean cajaActivaBloqueada() {
        try {
            CajasCODTO caja = getBusiness().cajaActiva();

            if (caja == null) {
                return false;
            } else {
                return getBusiness().estaBloqueada(caja.getId());
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/bloquearCajaActiva")
    public boolean bloquearCajaActiva() {
        try {
            CajasCODTO caja = getBusiness().cajaActiva();

            if (caja == null) {
                return false;
            } else {
                return getBusiness().bloquearCaja(caja.getId());
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/liberarCajaActiva")
    public void liberarCajaActiva() {
        try {
            CajasCODTO caja = getBusiness().cajaActiva();

            if (caja != null) {
                getBusiness().liberarCaja(caja.getId());
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
