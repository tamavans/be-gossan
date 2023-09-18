package es.gossan.be.system.lucene.business;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;
import org.apache.lucene.search.SortedNumericSortField;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.Context;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument;
import es.gossan.common.dto.lucene.IndexAllStatusDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;

@Component("luceneIncidenceBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LuceneIncidenceBusiness implements SearchLuceneIncidence, IndexLuceneIncidenceBusiness {

    private static final Logger logger = Logger.getLogger(LuceneIncidenceBusiness.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;
    @Autowired
    private GosSecurity gosSecurity;

    private static final int DELAY = 5000;
    private static final int MAX_HITS = 200;
    private static final String FALTA_PARAMETRO = "Falta parámetro %s";

    private static final String KEY_APPLICATION_EXECUTOR = "executor";
    private static final String KEY_APPLICATION_INDEX_ALL_STATUS = "indexAllStatus";
    private static final String KEY_APPLICATION_INDEX_ALL_STOP = "indexAllStop";

    private boolean active;
    private boolean indexExist;
    private Path pathDirectory;
    private String applicationMapPreKey;
    private boolean activeSearch;
    private IndexAllStatusDTO indexAllStatus;
    private Executor executor;

    @PostConstruct
    public void init() throws BusinessException {
        active = true;
        indexExist = false;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_INCIDENCIA_URL);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            logger.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.LUCENE_INCIDENCIA_URL));
            active = false;
        } else {
            pathDirectory = Paths.get(param.getValor());

            if (pathDirectory == null) {
                logger.warn(String.format("Directorio %s no válido", param.getValor()));
                active = false;
            } else {
                indexExist = Files.exists(pathDirectory) && Files.isDirectory(pathDirectory);
            }
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVE_LUCENE_SEARCH_INCIDENCE);
        activeSearch = param != null && !StringUtils.isBlank(param.getValor());

        if (active) {
            applicationMapPreKey = LuceneIncidenceBusiness.class.getName() + "." + gosSecurity.getContextApp().getProfile() + ".";

            if (Context.app.getAttribute(applicationMapPreKey + KEY_APPLICATION_INDEX_ALL_STATUS) == null) {
                Context.app.setAttribute(applicationMapPreKey + KEY_APPLICATION_INDEX_ALL_STATUS, new IndexAllStatusDTO());
            }

            indexAllStatus = (IndexAllStatusDTO) Context.app.getAttribute(applicationMapPreKey + KEY_APPLICATION_INDEX_ALL_STATUS);

            if (Context.app.getAttribute(applicationMapPreKey + KEY_APPLICATION_EXECUTOR) == null) {
                Context.app.setAttribute(applicationMapPreKey + KEY_APPLICATION_EXECUTOR, Executors.newSingleThreadExecutor());
            }

            executor = (Executor) Context.app.getAttribute(applicationMapPreKey + KEY_APPLICATION_EXECUTOR);
        }
    }

    @Override
    public void indexAll() throws BusinessException, RuleException {
        try {
            if (!active) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_LUCENE_INCIDENCE_BUSINESS_FUNCTIONALITY_NOT_ACTIVE));
            }

            if (!indexAllRunningWait()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_LUCENE_INCIDENCE_BUSINESS_INDEX_ALL_IS_RUNNING));
            }

            logger.info("Index all incidence: Start");

            indexAllStatus.setStartDate(new Date());
            indexAllStatus.setEndDate(null);
            indexAllStatus.setProcessPercentage(0f);

            setIndexAllStop(false);

            Path indexPath = createNewIndexPath();

            if (indexPath != null) {

                Date maxFecIntroduccion = incidenciasPasosSPBusiness.maxFecIntroduccion();
                Date minFecIntroduccion = incidenciasPasosSPBusiness.minFecIntroduccion();

                if (maxFecIntroduccion != null && minFecIntroduccion != null) {

                    int numDiasProcesar = UtilsEnum.instance.numeroDiasEntreDosFechas(minFecIntroduccion, maxFecIntroduccion) + 1;
                    int numDiasProcesados = 0;

                    Calendar fechaProcesar = Calendar.getInstance();
                    fechaProcesar.setTime(maxFecIntroduccion);

                    while (!isIndexAllStop() && fechaProcesar.getTime().compareTo(minFecIntroduccion) >= 0) {
                        logger.info("Index all incidence: Processing " + new SimpleDateFormat("dd/MM/yyyy").format(fechaProcesar.getTime()));

                        IncidenciasPasosSPDTO incidenciasPasosFind = new IncidenciasPasosSPDTO();

                        incidenciasPasosFind.setFecIntroduccion(fechaProcesar.getTime());
                        incidenciasPasosFind.setFecHasta(fechaProcesar.getTime());

                        List<IncidenciasPasosSPDTO> listIncidenciasPasosIndexar = incidenciasPasosSPBusiness.find(incidenciasPasosFind);

                        if (listIncidenciasPasosIndexar != null && !listIncidenciasPasosIndexar.isEmpty()) {

                            // Carga la información extra de las incidencias superiores al índice 101, las 101 primeras ya viene la
                            // información al hacer el find
                            if (listIncidenciasPasosIndexar.size() > 101) {
                                incidenciasPasosSPBusiness.loadExtraData(listIncidenciasPasosIndexar, 102, listIncidenciasPasosIndexar.size() - 1);
                            }

                            executor.execute(new CreateIncidenceLuceneRunnableImpl(indexPath, listIncidenciasPasosIndexar));
                        }

                        fechaProcesar.add(Calendar.DAY_OF_MONTH, -1);

                        numDiasProcesados++;

                        indexAllStatus.setProcessPercentage((float) numDiasProcesados * 100 / numDiasProcesar);

                        UtilsEnum.instance.sleep(DELAY);
                    }
                }
            }
        } catch (IOException | GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } finally {
            indexAllRunningSignal();

            indexAllStatus.setEndDate(new Date());

            logger.info("Index all incidence: End");
        }
    }

    // Si no está el proceso en ejecución, permite la ejecución
    private boolean indexAllRunningWait() {
        synchronized (LuceneIncidenceBusiness.class) {
            if (!indexAllStatus.isRunning()) {
                indexAllStatus.setRunning(true);
                return true;
            } else {
                return false;
            }
        }
    }

    private void indexAllRunningSignal() {
        synchronized (LuceneIncidenceBusiness.class) {
            indexAllStatus.setRunning(false);
        }
    }

    private Path createNewIndexPath() throws IOException {
        File directory = pathDirectory.toFile();

        if (directory.exists()) {
            for (File file : directory.listFiles()) {
                Files.delete(file.toPath());
            }
        } else {
            directory.mkdirs();
        }

        return pathDirectory;
    }

    public List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidenciasPasos) throws RuleException, BusinessException {
        if (!active) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_LUCENE_INCIDENCE_BUSINESS_FUNCTIONALITY_NOT_ACTIVE));
        }

        if (!indexExist) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_LUCENE_INCIDENCE_BUSINESS_INDEX_NOT_EXIST));
        }

        List<IncidenciasPasosSPDTO> listIncidenciasPasos = new ArrayList<>();

        try {
            try (Directory directory = FSDirectory.open(pathDirectory);

                    DirectoryReader dr = DirectoryReader.open(directory);) {

                IndexSearcher searcher = new IndexSearcher(dr);

                LuceneQuery incidenceQuery = LuceneParserIncidence.get.queryFromIncidence(incidenciasPasos);

                MultiFieldQueryParser queryParser = new MultiFieldQueryParser(incidenceQuery.getFields().toArray(new String[] {}),
                        new ClassicAnalyzer());
                queryParser.setAllowLeadingWildcard(true);

                Query query = queryParser.parse(incidenceQuery.getQueryString());
                TopDocs topDocs = searcher.search(query, Integer.MAX_VALUE,
                        new Sort(new SortField(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name(), Type.STRING, true),
                                new SortedNumericSortField(IncidenciaFieldsLuceneDocument.ID.name(), Type.LONG, true)));

                ScoreDoc[] hits = topDocs.scoreDocs;
                for (int i = 0; i < hits.length; i++) {
                    int docId = hits[i].doc;
                    Document d = searcher.doc(docId);
                    listIncidenciasPasos.add(LuceneParserIncidence.get.incidenceFromDocument(d));
                }

            }
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (ParseException e) {
            logger.error(e.getMessage(), e);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_EXPRESSION.getCode(), e);
        }

        return listIncidenciasPasos;
    }

    @Override
    public List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO queryDTO) throws RuleException, BusinessException {
        return this.search(queryDTO, IncidenciaFieldsLuceneDocument.valuesAsString());
    }

    @Override
    public List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO queryDTO, String[] fields) throws RuleException, BusinessException {

        if (!active) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_LUCENE_INCIDENCE_BUSINESS_FUNCTIONALITY_NOT_ACTIVE));
        }

        if (!indexExist) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_LUCENE_INCIDENCE_BUSINESS_INDEX_NOT_EXIST));
        }

        List<IncidenciasPasosSPDTO> listIncidenciasPasos = new ArrayList<>();

        // comprobamos que se ha informado una query string
        if (queryDTO != null && !StringUtils.isBlank(queryDTO.getQueryString())) {
            try {
                try (Directory directory = FSDirectory.open(pathDirectory);

                        DirectoryReader dr = DirectoryReader.open(directory);) {

                    IndexSearcher searcher = new IndexSearcher(dr);

                    // StandardAnalyzer
                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(fields, new ClassicAnalyzer());
                    queryParser.setAllowLeadingWildcard(true);

                    Query query = queryParser.parse(queryDTO.getQueryString());

                    TopDocs topDocs = searcher.search(query, MAX_HITS);

                    ScoreDoc[] hits = topDocs.scoreDocs;

                    for (int i = 0; i < hits.length; i++) {
                        int docId = hits[i].doc;
                        Document d = searcher.doc(docId);
                        listIncidenciasPasos.add(LuceneParserIncidence.get.incidenceFromDocument(d));
                    }

                }
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (ParseException e) {
                logger.error(e.getMessage(), e);
                throw new BusinessException(BusinessErrorCode.ILLEGAL_EXPRESSION.getCode(), e);
            }
        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SEARCH_EMPTY_QUERY_STRING));
        }

        return listIncidenciasPasos;
    }

    @Override
    public void createDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        try {
            if (!indexExist) {
                return;
            }

            executor.execute(new CreateIncidenceLuceneRunnableImpl(pathDirectory, Collections.singletonList(getEntity(incidenciasPasos))));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private IncidenciasPasosSPDTO getEntity(IncidenciasPasosSPDTO incidenciasPasos) throws BusinessException, RuleException {
        List<IncidenciasPasosSPDTO> listIncidenciasPasos = incidenciasPasosSPBusiness
                .find(new IncidenciasPasosSPDTO(incidenciasPasos.getIncidencia().getId()));
        return listIncidenciasPasos.get(0);
    }

    @Override
    public void updateDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        try {
            if (!indexExist) {
                return;
            }

            executor.execute(new UpdateIncidenceLuceneRunnableImpl(pathDirectory, getEntity(incidenciasPasos)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void deleteDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        try {
            if (!indexExist) {
                return;
            }

            executor.execute(new DeleteIncidenceLuceneRunnableImpl(pathDirectory, incidenciasPasos));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void indexAllStop() {
        setIndexAllStop(true);
    }

    private void setIndexAllStop(boolean stop) {
        Context.app.setAttribute(applicationMapPreKey + KEY_APPLICATION_INDEX_ALL_STOP, stop);
    }

    private boolean isIndexAllStop() {
        if (Context.app.getAttribute(applicationMapPreKey + KEY_APPLICATION_INDEX_ALL_STOP) == null) {
            return false;
        } else {
            return (boolean) Context.app.getAttribute(applicationMapPreKey + KEY_APPLICATION_INDEX_ALL_STOP);
        }
    }

    @Override
    public boolean isActiveSearch() {
        return activeSearch;
    }

    @Override
    public IndexAllStatusDTO getIndexAllStatus() {
        return new IndexAllStatusDTO(indexAllStatus);
    }
}
