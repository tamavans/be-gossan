package es.gossan.be.process.controllers;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.process.business.ProcessLuceneIncidenceIndexar;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PROCESS_LUCENE_INCIDENCE_INDEX.BASE)
public class ControllerProcessLuceneIncidenceIndexar extends ControllerManagedAsyncProcess<BasicDTO, BasicDTO, Date, Date, FailedItemDTO<Date>> {

    @Autowired
    ControllerProcessLuceneIncidenceIndexar(//
            ProcessLuceneIncidenceIndexar processLuceneIncidenceIndexar, //
            IUtilsMessages utilsMessages//
    ) {
        super(processLuceneIncidenceIndexar, utilsMessages);
    }
}
