package es.gossan.be.system.lucene.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;

public interface IndexLuceneIncidenceBusiness {

    void indexAll() throws BusinessException;

    void createDocument(IncidenciasPasosSPDTO incidence);

    void updateDocument(IncidenciasPasosSPDTO incidence);

    void deleteDocument(IncidenciasPasosSPDTO incidence);

}
