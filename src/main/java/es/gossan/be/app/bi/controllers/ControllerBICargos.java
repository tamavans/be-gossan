package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.bi.facturacion.mapper.CargosBIMapper;
import es.gossan.be.core.BasicController;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CARGOS)
public class ControllerBICargos extends BasicController<CargosBIDTO, CargosBIMapper, ICargosBIBusiness> {

    private static final int MAX_CARGOS_IN_REQUEST = 20000;
    private static Logger logger = LoggerFactory.getLogger(ControllerBICargos.class);

    @Autowired
    @Override
    protected void setBusiness(ICargosBIBusiness cargosBIBusiness) {
        super.setBusiness(cargosBIBusiness);
    }

    @Override
    protected CargosBIDTO getObjectFor(Long id) {
        return new CargosBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping(path = "/all")
    public void create(@RequestBody List<CargosBIDTO> cargosNew) {
        synchronized (ControllerBICargos.class) {
            try {
                if (cargosNew != null && !cargosNew.isEmpty()) {
                    if (cargosNew.size() > MAX_CARGOS_IN_REQUEST + 1)
                        throw new RuleException("No se pueden procesar más de " + MAX_CARGOS_IN_REQUEST + " por petición");
                    getBusiness().createAll(cargosNew);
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

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        try {
            getBusiness().delete(getBusiness().findById(getObjectFor(id)));
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
