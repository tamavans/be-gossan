package es.gossan.be.app.bi.controllers;

import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.be.app.bi.facturacion.mapper.PeriodosBIMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.GenPeriodoDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_PERIODOS)
public class ControllerBIPeriodos extends BasicController<PeriodosBIDTO, PeriodosBIMapper, IPeriodosBIBusiness> {

    private static Logger logger = Logger.getLogger(ControllerBIPeriodos.class);

    // private IUtilsMessages utilsMessages;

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

    @RequestMapping(path = "/obtenerFechaMaximaPeriodo/{codCiclo}", method = RequestMethod.GET)
    public Date obtenerFechaMaximaPeriodo(@PathVariable Long codCiclo) {
        try {
            PeriodosBIDTO dto = new PeriodosBIDTO();
            dto.setCodCiclo(codCiclo);
            return getBusiness().obtenerFechaMaximaPeriodo(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/generarPeriodos", method = RequestMethod.POST)
    public void generarPeriodos(@RequestBody GenPeriodoDTO dto) {
        try {
            getBusiness().generarPeriodos(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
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
    @RequestMapping(path = "/obtenerPeriodosEnRAPorClientes/{cliente}/{abonado}", method = RequestMethod.GET)
    public List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(@PathVariable Long cliente, @PathVariable Long abonado) {
        try {
            PeriodosBIDTO dto = new PeriodosBIDTO();
            dto.setCodCliente(cliente);
            dto.setCodAbonado(abonado);
            return getBusiness().obtenerPeriodosEnRAPorClientes(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerPeriodosPendienteCliente/{cliente}", method = RequestMethod.GET)
    public List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(@PathVariable Long cliente) {
        try {
            return getBusiness().obtenerPeriodosPendienteCliente(new PeriodosBIDTO().setCodClienteObject(cliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerPeriodoActualCiclo/{codCiclo}", method = RequestMethod.GET)
    public List<PeriodosBIDTO> obtenerPeriodoActualCiclo(@PathVariable Long codCiclo) {
        try {
            return getBusiness().obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(codCiclo));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(value = "/obtenerSiguientePeriodoAFacturarCliente/{codCliente}", method = RequestMethod.GET)
    public PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerSiguientePeriodoAFacturarCliente(new PeriodosBIDTO().setCodClienteObject(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
