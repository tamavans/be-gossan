package es.gossan.be.app.it.avatel.atenea;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.kernel.app.pr.IProvisionStatus;
import es.gossan.kernel.system.lucene.business.IGosLuceneBusiness;

@Component("rollbackIndexChangeSubscriberAtenea")
@Scope("prototype")
public class RollbackIndexChangeSubscriberAteneaImpl implements RollbackIndexChangeSubscriberAtenea {

    @Autowired
    private IProvisionStatus provisionStatus;
    @Autowired
    private IGosLuceneBusiness gosLuceneBusiness;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void rollbackIndexlucene(long origenCliente, long destinoCliente) {
        if (provisionStatus.isActive(ProvisionEnum.ATENEA)) {
            gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(origenCliente));
            gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(destinoCliente));
        }
    }
}
