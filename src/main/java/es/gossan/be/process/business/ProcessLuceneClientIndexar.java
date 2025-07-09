package es.gossan.be.process.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.it.verifactu.FailedItemDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.lucene.business.ILuceneClientBusiness;

@Component
@RequestScope
public class ProcessLuceneClientIndexar extends ManagedAsyncProcess<BasicDTO, ClienteCCDTO, FailedItemDTO<ClienteCCDTO>, ClienteCCDTO> {

    private final ILuceneClientBusiness luceneClientBusiness;

    @Autowired
    ProcessLuceneClientIndexar( //
            IContextApp contextApp, //
            ILuceneClientBusiness luceneClientBusiness //
    ) {
        super(ProcessLuceneClientIndexar.class.getName() + "." + contextApp.getProfile().name());
        this.luceneClientBusiness = luceneClientBusiness;
    }

    @Override
    protected List<ClienteCCDTO> getItems(BasicDTO data) throws BusinessException, ApiException, RuleException {
        if (!luceneClientBusiness.isActiveLucene())
            throw new RuleException(FinalKeyPropertiesEnum.LUCENE_MSG_FUNCTIONALITY_NOT_ACTIVE);

        // Limpiamos el directorio para generar el nuevo índice
        luceneClientBusiness.cleanPath();

        return luceneClientBusiness.findClientes();
    }

    @Override
    protected void processItem(ClienteCCDTO item) throws BusinessException, ApiException {
        luceneClientBusiness.createDocument(item, false);
    }

    @Override
    protected FailedItemDTO<ClienteCCDTO> getFailedItem(ClienteCCDTO item, Exception e) {
        FailedItemDTO<ClienteCCDTO> failedItem = new FailedItemDTO<>();
        failedItem.setObject(item);
        failedItem.setException(e.getMessage());
        return failedItem;
    }

}
