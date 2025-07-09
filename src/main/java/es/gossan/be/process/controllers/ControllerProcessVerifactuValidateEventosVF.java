package es.gossan.be.process.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ProcessVerifactuValidateEventosVF;
import es.gossan.common.dto.app.it.verifactu.EventoVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.FailedItemDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_VERIFACTU_VALIDATE_EVENTOS.BASE)
public class ControllerProcessVerifactuValidateEventosVF
        extends ControllerManagedAsyncProcess<EventoVFCriteriaDTO, EventoVFDTO, FailedItemDTO<EventoVFDTO>, EventoVFDTO> {

    @Autowired
    ControllerProcessVerifactuValidateEventosVF(//
            ProcessVerifactuValidateEventosVF processVerifactuValidateEventosVF, //
            IUtilsMessages utilsMessages//
    ) {
        super(processVerifactuValidateEventosVF, utilsMessages);
    }
}
