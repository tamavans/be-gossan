package es.gossan.be.process.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ProcessVerifactuValidateRegistrosVF;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_VERIFACTU_VALIDATE_REGISTROS.BASE)
public class ControllerProcessVerifactuValidateRegistrosVF
        extends ControllerManagedAsyncProcess<RegistroVFCriteriaDTO, BasicDTO, RegistroVFDTO, EventoVFDTO, FailedItemDTO<RegistroVFDTO>> {

    @Autowired
    ControllerProcessVerifactuValidateRegistrosVF(//
            ProcessVerifactuValidateRegistrosVF processVerifactuValidateRegistrosVF, //
            IUtilsMessages utilsMessages//
    ) {
        super(processVerifactuValidateRegistrosVF, utilsMessages);
    }
}
