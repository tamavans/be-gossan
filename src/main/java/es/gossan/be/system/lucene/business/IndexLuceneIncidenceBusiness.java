package es.gossan.be.system.lucene.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IndexAllStatusDTO;

public interface IndexLuceneIncidenceBusiness {

    void indexAll() throws BusinessException, RuleException;

    void createDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void updateDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void deleteDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void indexAllStop();

    IndexAllStatusDTO getIndexAllStatus();

}
