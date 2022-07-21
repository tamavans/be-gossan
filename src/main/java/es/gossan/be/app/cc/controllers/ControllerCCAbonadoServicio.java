package es.gossan.be.app.cc.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO)
public class ControllerCCAbonadoServicio {

    private static final Logger logger = Logger.getLogger(ControllerCCAbonadoServicio.class);

    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<AbonadoServicioCCDTO> obtenerTodos() {

        List<AbonadoServicioCCDTO> list = null;
        try {
            list = abonadoServicioCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @RequestMapping(path = "/{abonado}/{servicio}/{sec}", method = RequestMethod.GET)
    public AbonadoServicioCCDTO obtenerPorID(@PathVariable Long abonado, @PathVariable Long servicio, @PathVariable Long sec) {
        try {
            return abonadoServicioCCBusiness.findById(new AbonadoServicioCCDTO(abonado, servicio, sec));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<AbonadoServicioCCDTO> search(@RequestBody AbonadoServicioCCDTO AbonadoServicioCCDTO) {
        try {
            return abonadoServicioCCBusiness.find(AbonadoServicioCCDTO);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public AbonadoServicioCCDTO create(@RequestBody AbonadoServicioCCDTO newParam) {
        try {
            return abonadoServicioCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public AbonadoServicioCCDTO update(@RequestBody AbonadoServicioCCDTO modifyParam) {
        try {
            return abonadoServicioCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{abonado}/{servicio}/{sec}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long abonado, @PathVariable Long servicio, @PathVariable Long sec) {
        try {
            abonadoServicioCCBusiness.delete(new AbonadoServicioCCDTO(abonado, servicio, sec));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/vigentes/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(@PathVariable Long codAbonado) throws RuleException, BusinessException {
        try {
            return abonadoServicioCCBusiness.obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/todos/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(@PathVariable Long codAbonado) throws BusinessException {
        try {
            return abonadoServicioCCBusiness.obtenerTodosPorAbonado(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/ciclos-pendientes/{codAbonado}/{codServicio}", method = RequestMethod.GET)
    public Long obtenerCiclosPendientes(@PathVariable Long codAbonado, @PathVariable Long codServicio) throws BusinessException {
        try {
            return abonadoServicioCCBusiness.obtenerCiclosPendientes(new AbonadoServicioCCDTO(codAbonado, codServicio, null));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    // ----------------- SUSPENSIONES ---------------------//

    @RequestMapping(path = "/suspension", method = RequestMethod.POST)
    public void altaSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            dto.setAbonado(abonadosCCBusiness.getMinimalById(dto.getAbonado()));
            abonadoServicioCCBusiness.altaSuspension(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/suspension/all", method = RequestMethod.POST)
    public void altaSuspension(@RequestBody List<AbonadoServicioCCDTO> list) {
        try {
            if (list != null && !list.isEmpty()) {
                Map<Long, AbonadosCCDTO> cache = new HashMap<>();
                for (AbonadoServicioCCDTO as : list) {
                    if (cache.containsKey(as.getAbonado().getId())) {
                        as.setAbonado(cache.get(as.getAbonado().getId()));
                    } else {
                        as.setAbonado(abonadosCCBusiness.getMinimalById(as.getAbonado()));
                        cache.put(as.getId(), as.getAbonado());
                    }
                }
                cache = null;
                abonadoServicioCCBusiness.altaSuspension(list);
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/suspension", method = RequestMethod.PUT)
    public void actualizarSuspension(@RequestBody AbonadoServicioCCDTO dto) {

        try {
            abonadoServicioCCBusiness.actualizarSuspension(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/suspension/search", method = RequestMethod.POST)
    public List<AbonadoServicioCCDTO> buscarSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            return abonadoServicioCCBusiness.buscarSuspension(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/suspension/{codAbonado}/{codSec}", method = RequestMethod.DELETE)
    public void eliminarSuspension(@PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(codAbonado));
            AbonadoServicioCCDTO aservices = new AbonadoServicioCCDTO(abonado);
            aservices.setId(codSec);
            abonadoServicioCCBusiness.eliminarSuspension(aservices);
            aservices = null;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
