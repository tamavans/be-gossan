package es.gossan.be.app.cc.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO)
public class ControllerCCAbonadoServicio extends BasicController<AbonadoServicioCCDTO, AbonadoServicioCCMapper, IAbonadoServicioCCBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoServicio.class);

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Override
    @Autowired
    public void setBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        super.setBusiness(abonadoServicioCCBusiness);
    }

    @Override
    protected AbonadoServicioCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public AbonadoServicioCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public AbonadoServicioCCDTO create(AbonadoServicioCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoServicioCCDTO update(AbonadoServicioCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoServicioCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{abonado}/{servicio}/{sec}")
    public AbonadoServicioCCDTO obtenerPorAbonadoServicioSec(@PathVariable Long abonado, @PathVariable Long servicio, @PathVariable Long sec) {
        try {
            return getBusiness().findById(new AbonadoServicioCCDTO(abonado, servicio, sec));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/vigentes/{codAbonado}")
    public List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(@PathVariable Long codAbonado) throws RuleException, BusinessException {
        try {
            return getBusiness().obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/todos/{codAbonado}")
    public List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(@PathVariable Long codAbonado) throws BusinessException {
        try {
            return getBusiness().obtenerTodosPorAbonado(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/ciclos-pendientes/{codAbonado}/{codServicio}")
    public Long obtenerCiclosPendientes(@PathVariable Long codAbonado, @PathVariable Long codServicio) throws BusinessException {
        try {
            return getBusiness().obtenerCiclosPendientes(new AbonadoServicioCCDTO(codAbonado, codServicio, null));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    // ----------------- SUSPENSIONES ---------------------//

    @PostMapping(path = "/suspension")
    public void altaSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            dto.setAbonado(abonadosCCBusiness.getMinimalById(dto.getAbonado()));
            getBusiness().altaSuspension(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
                getBusiness().altaSuspension(list);
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/suspension")
    public void actualizarSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            getBusiness().actualizarSuspension(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/suspension/search")
    public List<AbonadoServicioCCDTO> buscarSuspension(@RequestBody AbonadoServicioCCDTO dto) {
        try {
            return getBusiness().buscarSuspension(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/suspension/{codAbonado}/{codSec}")
    public void eliminarSuspension(@PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(codAbonado));
            AbonadoServicioCCDTO aservices = new AbonadoServicioCCDTO(abonado);
            aservices.setId(codSec);
            getBusiness().eliminarSuspension(aservices);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
