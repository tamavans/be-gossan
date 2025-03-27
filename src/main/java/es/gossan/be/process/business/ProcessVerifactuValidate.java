package es.gossan.be.process.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import es.gossan.kernel.config.IContextApp;

@Component
public class ProcessVerifactuValidate extends ManagedAsyncProcess<Object> {

    @Autowired
    ProcessVerifactuValidate(IContextApp contextApp) {
        super(ProcessVerifactuValidate.class.getName() + "." + contextApp.getProfile().name());
    }

    @Override
    public void processItem(Object item) {
        // TODO Auto-generated method stub

    }

}
