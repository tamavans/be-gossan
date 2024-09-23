package es.gossan.be.app.bi.controllers;

import java.util.List;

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

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.IFacturaSimulacionBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.IFacturaSimulacionConceptoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionBIMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiOperation;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_FACTURASIMULACION)
public class ControllerBIFacturaSimulacion extends BasicController<FacturaSimulacionBIDTO, FacturaSimulacionBIMapper, IFacturaSimulacionBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIFacturaSimulacion.class);

    @Autowired
    @Override
    protected void setBusiness(IFacturaSimulacionBIBusiness IFacturaSimulacionBIBusiness) {
        super.setBusiness(IFacturaSimulacionBIBusiness);
    }

    @Autowired
    private IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness;

    @Override
    protected FacturaSimulacionBIDTO getObjectFor(Long id) {
        return new FacturaSimulacionBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @ApiOperation(value = "Simular facturación", notes = "Crea una simualción de factura para el periodo indicado.")
    @PostMapping(path = "/")
    public FacturaSimulacionBIDTO create(@RequestBody FacturaSimulacionBIDTO dto) {
        try {
            this.getBusiness().crearFactura(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        // de momento el proceso no nos devuelve id de la factura simulada.
        return new FacturaSimulacionBIDTO();
    }

    @Override
    @PutMapping(path = "/")
    public FacturaSimulacionBIDTO update(@RequestBody FacturaSimulacionBIDTO dto) {
        // TO-DO dejar de extender para evitar métodos no implementados que lanzan excepciones
        throw new BadRequestException();
    }

    @PostMapping(path = "/findLikeFactura")
    public List<FacturaBIDTO> searchAsFactura(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().findLikeFactura(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/facturasProcesadas")
    public Long facturasProcesadas(@RequestBody FacturaSimulacionBIDTO dto) {
        try {
            return getBusiness().facturasProcesadas(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerConceptos/{id}")
    public List<FacturaSimulacionConceptoBIDTO> obtenerConceptos(@PathVariable Long id) {
        try {
            return facturaSimulacionConceptoBIBusiness.find(new FacturaSimulacionConceptoBIDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/all")
    public Integer deleteAll() {
        try {
            return getBusiness().borrarTodasSimulaciones();
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
