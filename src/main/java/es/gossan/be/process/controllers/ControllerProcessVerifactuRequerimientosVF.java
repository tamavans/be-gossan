package es.gossan.be.process.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ProcessVerifactuRequerimientosVF;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.it.verifactu.FailedItemDTO;
import es.gossan.common.dto.app.it.verifactu.RequerimientoVFCriteriaDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_VERIFACTU_REQUERIMIENTOS.BASE)
public class ControllerProcessVerifactuRequerimientosVF
        extends ControllerManagedAsyncProcess<RequerimientoVFCriteriaDTO, FacturaBIDTO, FailedItemDTO<FacturaBIDTO>, FacturaBIDTO> {

    @Autowired
    ControllerProcessVerifactuRequerimientosVF(//
            ProcessVerifactuRequerimientosVF processVerifactuRequerimientosVF, //
            IUtilsMessages utilsMessages//
    ) {
        super(processVerifactuRequerimientosVF, utilsMessages);
    }
}
