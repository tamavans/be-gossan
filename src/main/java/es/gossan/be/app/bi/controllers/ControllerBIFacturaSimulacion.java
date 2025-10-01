package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.be.core.v2.BasicController;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionCriteriaBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.IFacturaSimulacionBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.IFacturaSimulacionConceptoBIBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;
import io.swagger.annotations.ApiOperation;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_FACTURASIMULACION)
public class ControllerBIFacturaSimulacion
        extends BasicController<FacturaSimulacionBIDTO, FacturaSimulacionCriteriaBIDTO, IFacturaSimulacionBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIFacturaSimulacion.class);

    private final IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness;

    @Autowired
    public ControllerBIFacturaSimulacion(//
            IFacturaSimulacionBIBusiness business, //
            ObjectMapper objectMapper, //
            IUtilsMessages utilsMessages, //
            IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness//
    ) {
        super(business, objectMapper, utilsMessages);

        this.facturaSimulacionConceptoBIBusiness = facturaSimulacionConceptoBIBusiness;
    }

    @Override
    protected FacturaSimulacionBIDTO getObjectFor(Long id) {
        return new FacturaSimulacionBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    // obtenerPorID

    // search

    @Override
    @ApiOperation(value = "Simular facturación", notes = "Crea una simualción de factura para el periodo indicado.")
    @PostMapping(path = "/")
    public FacturaSimulacionBIDTO create(@RequestBody FacturaSimulacionBIDTO dto) {
        try {
            this.getBusiness().crearFactura(dto);

            // de momento el proceso no nos devuelve id de la factura simulada.
            return new FacturaSimulacionBIDTO();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @ApiIgnore
    @Override
    public FacturaSimulacionBIDTO update(@RequestBody FacturaSimulacionBIDTO dto) {
        throw new ServiceUnavailableException();
    }

    // delete

    @ApiIgnore
    @Override
    public FacturaSimulacionBIDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PostMapping(path = "/findLikeFactura")
    public List<FacturaBIDTO> searchLikeFactura(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().findLikeFactura(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturasProcesadas")
    public Long facturasProcesadas(@RequestBody FacturaSimulacionCriteriaBIDTO dto) {
        try {
            return getBusiness().facturasProcesadas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerConceptos/{id}")
    public List<FacturaSimulacionConceptoBIDTO> obtenerConceptos(@PathVariable Long id) {
        try {
            return facturaSimulacionConceptoBIBusiness.find(new FacturaSimulacionConceptoBIDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/all")
    public Integer deleteAll() {
        try {
            return getBusiness().borrarTodasSimulaciones();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
