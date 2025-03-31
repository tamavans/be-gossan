package es.gossan.be.process.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ManagedAsyncProcess;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_VERIFACTU_VALIDATE.BASE)
public class ControllerProcessVerifactuValidate extends ControllerManagedAsyncProcess<Object, Object, Object> {

    @Autowired
    ControllerProcessVerifactuValidate(//
            ManagedAsyncProcess<Object, Object, Object> managedAsyncProcess, //
            IUtilsMessages utilsMessages//
    ) {
        super(managedAsyncProcess, utilsMessages);
    }

}
