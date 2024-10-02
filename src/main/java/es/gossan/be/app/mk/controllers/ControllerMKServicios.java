package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.mk.business.IServiciosMKBusiness;
import es.gossan.kernel.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_SERVICIOS)
public class ControllerMKServicios extends BasicController<ServiciosMKDTO, ServiciosMKMapper, IServiciosMKBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerMKServicios.class);

    @Override
    @Autowired
    public void setBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        super.setBusiness(serviciosMKBusiness);
    }

    @Override
    protected ServiciosMKDTO getObjectFor(Long id) {
        return new ServiciosMKDTO(id, null);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<ServiciosMKDTO> servicios) {
        try {
            getBusiness().modifyAll(servicios);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerPaquetes/{id}")
    public List<String> obtenerPaquetes(@PathVariable Long id) {
        try {
            return getBusiness().obtenerPaquetes(new ServiciosMKDTO(id, null));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/obtenerServiciosVigentes")
    public List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) {
        try {
            return getBusiness().obtenerServiciosVigentes(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerServiciosSinAsignar")
    public List<ServiciosMKDTO> obtenerServiciosSinAsignar() {
        try {
            return getBusiness().obtenerServiciosSinAsignar();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
