package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IServiciosMKBusiness;
import es.gossan.be.app.mk.mapper.ServiciosMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_SERVICIOS)
public class ControllerMKServicios extends BasicController<ServiciosMKDTO, ServiciosMKMapper, IServiciosMKBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerMKServicios.class);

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

    @RequestMapping(path = "/modifyAll", method = RequestMethod.PUT)
    public void modifyAll(@RequestBody List<ServiciosMKDTO> servicios) {
        try {
            getBusiness().modifyAll(servicios);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerPaquetes/{id}", method = RequestMethod.GET)
    public List<String> obtenerPaquetes(@PathVariable Long id) {
        try {
            return getBusiness().obtenerPaquetes(new ServiciosMKDTO(id, null));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerServiciosVigentes", method = RequestMethod.POST)
    public List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) {
        try {
            return getBusiness().obtenerServiciosVigentes(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerServiciosSinAsignar", method = RequestMethod.GET)
    public List<ServiciosMKDTO> obtenerServiciosSinAsignar() {
        try {
            return getBusiness().obtenerServiciosSinAsignar();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
