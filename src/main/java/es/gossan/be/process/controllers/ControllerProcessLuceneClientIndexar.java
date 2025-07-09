package es.gossan.be.process.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ProcessLuceneClientIndexar;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.it.verifactu.FailedItemDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_LUCENE_CLIENT_INDEX.BASE)
public class ControllerProcessLuceneClientIndexar
        extends ControllerManagedAsyncProcess<BasicDTO, ClienteCCDTO, FailedItemDTO<ClienteCCDTO>, ClienteCCDTO> {

    @Autowired
    ControllerProcessLuceneClientIndexar(//
            ProcessLuceneClientIndexar processLuceneClientIndexar, //
            IUtilsMessages utilsMessages//
    ) {
        super(processLuceneClientIndexar, utilsMessages);
    }
}
