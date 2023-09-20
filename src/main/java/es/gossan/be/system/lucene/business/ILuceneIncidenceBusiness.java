package es.gossan.be.system.lucene.business;

import java.util.List;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IndexAllStatusDTO;

public interface ILuceneIncidenceBusiness {

    void indexAll() throws BusinessException, RuleException;

    void createDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void updateDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void deleteDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void indexAllStop();

    IndexAllStatusDTO getIndexAllStatus();

    boolean isActiveLucence();

    List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException, ApiException;

    boolean isActiveSearch();

}
