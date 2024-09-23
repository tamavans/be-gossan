package es.gossan.be.app.bi.controllers;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.PeriodosBIMapper;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.GenPeriodoDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_PERIODOS)
public class ControllerBIPeriodos extends BasicController<PeriodosBIDTO, PeriodosBIMapper, IPeriodosBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIPeriodos.class);

    @Override
    @Autowired
    public void setBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        super.setBusiness(periodosBIBusiness);
    }

    @Override
    protected PeriodosBIDTO getObjectFor(Long id) {
        return new PeriodosBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerFechaMaximaPeriodo/{codCiclo}")
    public Date obtenerFechaMaximaPeriodo(@PathVariable Long codCiclo) {
        try {
            PeriodosBIDTO dto = new PeriodosBIDTO();
            dto.setCodCiclo(codCiclo);
            return getBusiness().obtenerFechaMaximaPeriodo(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/generarPeriodos")
    public void generarPeriodos(@RequestBody GenPeriodoDTO dto) {
        try {
            getBusiness().generarPeriodos(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    /**
     * Listado de periodos en ra. ver dao.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    @GetMapping(path = "/obtenerPeriodosEnRAPorClientes/{cliente}/{abonado}")
    public List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(@PathVariable Long cliente, @PathVariable Long abonado) {
        try {
            PeriodosBIDTO dto = new PeriodosBIDTO();
            dto.setCodCliente(cliente);
            dto.setCodAbonado(abonado);
            return getBusiness().obtenerPeriodosEnRAPorClientes(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerPeriodosPendienteCliente/{cliente}")
    public List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(@PathVariable Long cliente) {
        try {
            return getBusiness().obtenerPeriodosPendienteCliente(new PeriodosBIDTO().setCodClienteObject(cliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerPeriodoActualCiclo/{codCiclo}")
    public List<PeriodosBIDTO> obtenerPeriodoActualCiclo(@PathVariable Long codCiclo) {
        try {
            return getBusiness().obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(codCiclo));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(value = "/obtenerSiguientePeriodoAFacturarCliente/{codCliente}")
    public PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerSiguientePeriodoAFacturarCliente(new PeriodosBIDTO().setCodClienteObject(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
