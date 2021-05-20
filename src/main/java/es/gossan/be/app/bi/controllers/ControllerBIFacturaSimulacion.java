package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.simulacion.business.IFacturaSimulacionBIBusiness;
import es.gossan.be.app.bi.facturacion.simulacion.business.IFacturaSimulacionConceptoBIBusiness;
import es.gossan.be.app.bi.facturacion.simulacion.mapper.FacturaSimulacionBIMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_FACTURASIMULACION)
public class ControllerBIFacturaSimulacion extends BasicController<FacturaSimulacionBIDTO, FacturaSimulacionBIMapper, IFacturaSimulacionBIBusiness> {

    private static Logger logger = Logger.getLogger(ControllerBIFacturaSimulacion.class);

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
    @ApiImplicitParams({ @ApiImplicitParam(name = "codCliente", dataType = "long", value = "Obligatorio. Identifica al cliente."),
            @ApiImplicitParam(name = "codPeriodo", dataType = "long", value = "Obligatorio. Identifica el periodo a simular.") })
    @RequestMapping(path = "/", method = RequestMethod.POST)
    public FacturaSimulacionBIDTO create(@RequestBody FacturaSimulacionBIDTO dto) {
        try {
            this.getBusiness().crearFactura(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        // de momento el proceso no nos devuelve id de la factura simulada.
        return new FacturaSimulacionBIDTO();
    }

    @Override
    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public FacturaSimulacionBIDTO update(@RequestBody FacturaSimulacionBIDTO dto) {
        throw new BadRequestException();
    }

    @RequestMapping(path = "/findLikeFactura", method = RequestMethod.POST)
    public List<FacturaBIDTO> searchAsFactura(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().findLikeFactura(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/facturasProcesadas", method = RequestMethod.POST)
    public Long facturasProcesadas(@RequestBody FacturaSimulacionBIDTO dto) {
        try {
            return getBusiness().facturasProcesadas(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerConceptos/{id}", method = RequestMethod.GET)
    public List<FacturaSimulacionConceptoBIDTO> obtenerConceptos(@PathVariable Long id) {
        try {
            return facturaSimulacionConceptoBIBusiness.find(new FacturaSimulacionConceptoBIDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/all", method = RequestMethod.DELETE)
    public Integer deleteAll() {
        try {
            return getBusiness().borrarTodasSimulaciones();
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
