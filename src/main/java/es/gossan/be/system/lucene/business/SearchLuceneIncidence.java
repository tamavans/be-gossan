package es.gossan.be.system.lucene.business;

import java.util.List;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;

public interface SearchLuceneIncidence {

    List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException;

    List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO query) throws RuleException, BusinessException;

    List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO query, String[] fields) throws RuleException, BusinessException;

    boolean isActiveSearch();

}
