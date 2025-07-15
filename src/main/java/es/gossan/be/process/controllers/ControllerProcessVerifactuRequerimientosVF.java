package es.gossan.be.process.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ProcessVerifactuRequerimientosVF;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.it.verifactu.RequerimientoVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RequerimientoVFValuesDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_VERIFACTU_REQUERIMIENTOS.BASE)
public class ControllerProcessVerifactuRequerimientosVF extends
        ControllerManagedAsyncProcess<RequerimientoVFCriteriaDTO, RequerimientoVFValuesDTO, FacturaBIDTO, FacturaBIDTO, FailedItemDTO<FacturaBIDTO>> {

    @Autowired
    ControllerProcessVerifactuRequerimientosVF(//
            ProcessVerifactuRequerimientosVF processVerifactuRequerimientosVF, //
            IUtilsMessages utilsMessages//
    ) {
        super(processVerifactuRequerimientosVF, utilsMessages);
    }
}
