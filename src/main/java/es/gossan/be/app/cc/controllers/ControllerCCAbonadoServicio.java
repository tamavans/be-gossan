package es.gossan.be.app.cc.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO)
public class ControllerCCAbonadoServicio {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoServicio.class);

    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;

    @GetMapping(path = "/")
    public List<AbonadoServicioCCDTO> obtenerTodos() {

        List<AbonadoServicioCCDTO> list = null;
        try {
            list = abonadoServicioCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/{abonado}/{servicio}/{sec}")
    public AbonadoServicioCCDTO obtenerPorID(@PathVariable Long abonado, @PathVariable Long servicio, @PathVariable Long sec) {
        try {
            return abonadoServicioCCBusiness.findById(new AbonadoServicioCCDTO(abonado, servicio, sec));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<AbonadoServicioCCDTO> search(@RequestBody AbonadoServicioCCDTO AbonadoServicioCCDTO) {
        try {
            return abonadoServicioCCBusiness.find(AbonadoServicioCCDTO);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/vigentes/{codAbonado}")
    public List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(@PathVariable Long codAbonado) throws RuleException, BusinessException {
        try {
            return abonadoServicioCCBusiness.obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/todos/{codAbonado}")
    public List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(@PathVariable Long codAbonado) throws BusinessException {
        try {
            return abonadoServicioCCBusiness.obtenerTodosPorAbonado(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/ciclos-pendientes/{codAbonado}/{codServicio}")
    public Long obtenerCiclosPendientes(@PathVariable Long codAbonado, @PathVariable Long codServicio) throws BusinessException {
        try {
            return abonadoServicioCCBusiness.obtenerCiclosPendientes(new AbonadoServicioCCDTO(codAbonado, codServicio, null));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    // ----------------- SUSPENSIONES ---------------------//

    @PostMapping(path = "/suspension")
    public void altaSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            dto.setAbonado(abonadosCCBusiness.getMinimalById(dto.getAbonado()));
            abonadoServicioCCBusiness.altaSuspension(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/suspension/all")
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
                abonadoServicioCCBusiness.altaSuspension(list);
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/suspension")
    public void actualizarSuspension(@RequestBody AbonadoServicioCCDTO dto) {

        try {
            abonadoServicioCCBusiness.actualizarSuspension(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/suspension/search")
    public List<AbonadoServicioCCDTO> buscarSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            return abonadoServicioCCBusiness.buscarSuspension(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/suspension/{codAbonado}/{codSec}")
    public void eliminarSuspension(@PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(codAbonado));
            AbonadoServicioCCDTO aservices = new AbonadoServicioCCDTO(abonado);
            aservices.setId(codSec);
            abonadoServicioCCBusiness.eliminarSuspension(aservices);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
