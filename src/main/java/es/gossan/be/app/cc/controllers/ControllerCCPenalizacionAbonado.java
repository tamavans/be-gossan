package es.gossan.be.app.cc.controllers;

import java.text.SimpleDateFormat;
import java.util.Date;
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

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.abonados.business.IPenalizacionAbonadoCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionAbonadoCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO)
public class ControllerCCPenalizacionAbonado
        extends BasicController<PenalizacionAbonadoCCDTO, PenalizacionAbonadoCCMapper, IPenalizacionAbonadoCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCPenalizacionAbonado.class);

    @Override
    @Autowired
    public void setBusiness(IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness) {
        super.setBusiness(penalizacionAbonadoCCBusiness);
    }

    @Override
    protected PenalizacionAbonadoCCDTO getObjectFor(Long id) {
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
    public PenalizacionAbonadoCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PenalizacionAbonadoCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codAbonado}/{id}")
    public PenalizacionAbonadoCCDTO obtenerPorCodAbonadoId(@PathVariable Long id, @PathVariable Long codAbonado) {
        try {
            PenalizacionAbonadoCCDTO pen = new PenalizacionAbonadoCCDTO(codAbonado);
            pen.setPenalizacion(new PenalizacionCCDTO(id));
            return getBusiness().findById(pen);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codAbonado}/{id}")
    public void deleteCodAbonadoId(@PathVariable Long id, @PathVariable Long codAbonado) {
        try {
            PenalizacionAbonadoCCDTO pen = new PenalizacionAbonadoCCDTO(codAbonado);
            pen.setPenalizacion(new PenalizacionCCDTO(id));
            getBusiness().delete(pen);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/tiene-permanencia/{codCliente}/{codAbonado}/{fecha}")
    public PenalizacionAbonadoCCDTO tienePermanencia(@PathVariable long codCliente, @PathVariable long codAbonado, @PathVariable String fecha) {
        try {
            // TO-DO: A esto habría que darle una vuelta, meterlo en en business, por ejemplo, y evitar el return null
            AbonadosCCDTO abonado = new AbonadosCCDTO(codAbonado);
            abonado.setCliente(new ClienteCCDTO(codCliente));
            try {
                abonado.setFecBaja(new SimpleDateFormat(Constantes.DateFormat.EU_DATE_COMPACT).parse(fecha));
            } catch (Exception ex) {
                throw new BadRequestException();
            }
            PenalizacionAbonadoCCDTO penalizacion = new PenalizacionAbonadoCCDTO(abonado.getId());
            List<PenalizacionAbonadoCCDTO> list = getBusiness().find(penalizacion);
            if (list != null && !list.isEmpty()) {
                penalizacion = list.get(0);

                if (!abonado.getFecBaja().before(penalizacion.getFecDesde())) {

                    penalizacion.setCodCliente(abonado.getCliente().getId());
                    abonado.setPenalizacion(penalizacion);
                    Long dias = getBusiness().diasRestantePenalizacion(penalizacion, abonado.getFecBaja());
                    if (dias != null && dias > 0) {
                        return penalizacion;
                    }
                }
            }

            return null;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/calcular-importe-penalizacion/{fecha}")
    Double calcularImportePenalizacion(@RequestBody PenalizacionAbonadoCCDTO dto, @PathVariable String fecha) {
        try {
            return getBusiness().calcularImportePenalizacion(dto, new SimpleDateFormat(Constantes.DateFormat.EU_DATE_COMPACT).parse(fecha));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/calcular-importe-penalizacion-sin-impuestos/{fecha}")
    Double calcularImportePenalizacionSinImpuestos(@RequestBody PenalizacionAbonadoCCDTO dto, @PathVariable String fecha) {
        try {
            return getBusiness().calcularImportePenalizacionSinImpuestos(dto, new SimpleDateFormat(Constantes.DateFormat.EU_DATE_COMPACT).parse(fecha));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/calcular-fecha-fin-penalizacion")
    Date calcularFechaFinPenalizacion(@RequestBody PenalizacionAbonadoCCDTO dto) {
        try {
            return getBusiness().calcularFechaFinPenalizacion(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/dias-restante-penalizacion/{fecha}")
    Long diasRestantePenalizacion(@RequestBody PenalizacionAbonadoCCDTO dto, @PathVariable String fecha) {
        try {
            return getBusiness().diasRestantePenalizacion(dto, new SimpleDateFormat(Constantes.DateFormat.EU_DATE_COMPACT).parse(fecha));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
