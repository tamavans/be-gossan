package es.gossan.be.system.lucene.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IndexAllStatusDTO;

public interface ILuceneIncidenceBusiness {

    void indexAll() throws BusinessException, RuleException, ApiException;

    void createDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void updateDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void deleteDocument(long codIncidence);

    void indexAllStop();

    IndexAllStatusDTO getIndexAllStatus();

    boolean isActiveLucene();

    List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException, ApiException;

    boolean isActiveSearch();

}
