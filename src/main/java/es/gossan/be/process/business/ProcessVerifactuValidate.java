package es.gossan.be.process.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import es.gossan.kernel.config.IContextApp;

@Component
@SessionScope
public class ProcessVerifactuValidate extends ManagedAsyncProcess<Object, Object, Object> {

    @Autowired
    ProcessVerifactuValidate(IContextApp contextApp) {
        super(ProcessVerifactuValidate.class.getName() + "." + contextApp.getProfile().name());
    }

    @Override
    public void processItem(Object item) {
        // TODO Auto-generated method stub

    }

    @Override
    public List<Object> getItems(Object query) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object getFailedItem(Object item, Exception e) {
        // TODO Auto-generated method stub
        return null;
    }

}
