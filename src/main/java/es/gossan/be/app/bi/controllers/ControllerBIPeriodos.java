package es.gossan.be.app.bi.controllers;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.bi.facturacion.GenPeriodoDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.PeriodosBIMapper;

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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/generarPeriodos")
    public void generarPeriodos(@RequestBody GenPeriodoDTO dto) {
        try {
            getBusiness().generarPeriodos(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Listado de periodos en ra. ver dao.
     */
    @GetMapping(path = "/obtenerPeriodosEnRAPorClientes/{cliente}/{abonado}")
    public List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(@PathVariable Long cliente, @PathVariable Long abonado) {
        try {
            PeriodosBIDTO dto = new PeriodosBIDTO();
            dto.setCodCliente(cliente);
            dto.setCodAbonado(abonado);
            return getBusiness().obtenerPeriodosEnRAPorClientes(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerPeriodosPendienteCliente/{cliente}")
    public List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(@PathVariable Long cliente) {
        try {
            return getBusiness().obtenerPeriodosPendienteCliente(PeriodosBIDTO.builder().codCliente(cliente).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerPeriodoActualCiclo/{codCiclo}")
    public List<PeriodosBIDTO> obtenerPeriodoActualCiclo(@PathVariable Long codCiclo) {
        try {
            return getBusiness().obtenerPeriodoActualCiclo(PeriodosBIDTO.builder().codCiclo(codCiclo).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(value = "/obtenerSiguientePeriodoAFacturarCliente/{codCliente}")
    public PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerSiguientePeriodoAFacturarCliente(PeriodosBIDTO.builder().codCliente(codCliente).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
