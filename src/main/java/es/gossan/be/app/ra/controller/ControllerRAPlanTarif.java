package es.gossan.be.app.ra.controller;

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
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.re.informes.PlanTarifExportDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IPlanTarifRABusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_PLANTARIF)
public class ControllerRAPlanTarif { // No es posible heredar de BasicController, en los métodos obtenerPorID y delete el tipo de datos del parámetro
                                     // es un String en lugar de un Long.

    private Logger logger = LoggerFactory.getLogger(ControllerRAPlanTarif.class);

    @Autowired
    private IPlanTarifRABusiness planTarifRABusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @GetMapping(path = "/")
    public List<PlanTarifRADTO> obtenerTodos() {
        try {
            return planTarifRABusiness.findAll(null);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{id}")
    public PlanTarifRADTO obtenerPorID(@PathVariable String id) {
        try {
            return planTarifRABusiness.findById(new PlanTarifRADTO(id));
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search")
    public List<PlanTarifRADTO> search(@RequestBody PlanTarifRADTO dto) {
        try {
            return planTarifRABusiness.find(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/exportarPlanTarifarioCSV")
    public StreamDTO exportarPlanTarifarioCSV(@RequestBody PlanTarifRADTO dto) {
        try {
            byte[] contenidoCSV = planTarifRABusiness.exportarPlanTarifarioToByteArray(dto);
            StreamDTO archivoCsvStream = null;
            if (contenidoCSV != null) {
                archivoCsvStream = new StreamDTO(contenidoCSV, //
                        TipoReportingEnum.CSV.getContentType(), //
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PLAN_TARIFARIO_NAME));
            }
            return archivoCsvStream;
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/exportarPlanTarifario")
    public List<PlanTarifExportDTO> exportarPlanTarifario(@RequestBody PlanTarifRADTO dto) {
        try {
            return planTarifRABusiness.exportarPlanTarifario(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
