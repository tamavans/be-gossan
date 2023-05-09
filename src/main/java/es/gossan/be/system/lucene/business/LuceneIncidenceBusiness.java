package es.gossan.be.system.lucene.business;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.ParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;

@Component("luceneIncidenceBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LuceneIncidenceBusiness implements SearchLuceneIncidence, IndexLuceneIncidenceBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -548731251320337753L;
    private static final Logger logger = Logger.getLogger(LuceneIncidenceBusiness.class);
    private static final int MAX_HITS = 200;

    private static final Executor executor = Executors.newSingleThreadExecutor();

    @Autowired(required = true)
    private ParamGSBusiness paramGSBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    private static boolean indexing = false;

    @Override
    public void indexAll() throws BusinessException {

        if (setStartIndexing()) {

            logger.info("Index incidence: Start");

            try {
                File indexPath = createNewIndexPath();

                if (indexPath != null) {
                    Date maxFecIntroduccion = incidenciasPasosSPBusiness.maxFecIntroduccion();
                    Date minFecIntroduccion = incidenciasPasosSPBusiness.minFecIntroduccion();

                    if (maxFecIntroduccion != null && minFecIntroduccion != null) {

                        Calendar fechaProcesar = Calendar.getInstance();
                        fechaProcesar.setTime(maxFecIntroduccion);

                        while (fechaProcesar.getTime().compareTo(minFecIntroduccion) >= 0) {
                            logger.info("Index incidence: Processing " + new SimpleDateFormat("dd/MM/yyyy").format(fechaProcesar.getTime()));

                            IncidenciasPasosSPDTO incidenciasPasosFind = new IncidenciasPasosSPDTO();

                            incidenciasPasosFind.setFecIntroduccion(fechaProcesar.getTime());
                            incidenciasPasosFind.setFecHasta(fechaProcesar.getTime());

                            List<IncidenciasPasosSPDTO> listIncidenciasPasosIndexar = incidenciasPasosSPBusiness.find(incidenciasPasosFind);

                            if (listIncidenciasPasosIndexar != null && !listIncidenciasPasosIndexar.isEmpty()) {
                                indexIncidenceList(indexPath, incidenciasPasosSPBusiness, listIncidenciasPasosIndexar);
                            }

                            fechaProcesar.add(Calendar.DAY_OF_MONTH, -1);

                            UtilsEnum.instance.sleep(10000);
                        }
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            } finally {
                setStopIndexing();
            }

            logger.info("Index incidence: End");
        }
    }

    private boolean setStartIndexing() {
        synchronized (LuceneIncidenceBusiness.class) {
            if (indexing) {
                return false;
            } else {
                indexing = true;
                return true;
            }
        }
    }

    private void setStopIndexing() {
        synchronized (LuceneIncidenceBusiness.class) {
            indexing = false;
        }
    }

    private File createNewIndexPath() {
        File pathDirectory = null;

        Path path = pathDirectoryIndex();

        if (path != null) {
            pathDirectory = path.toFile();

            if (pathDirectory.exists()) {
                for (File oldIndice : pathDirectory.listFiles()) {
                    oldIndice.delete();
                }
            } else {
                pathDirectory.mkdirs();
            }
        }

        return pathDirectory;
    }

    private Path pathDirectoryIndex() {
        try {
            String stringPath = paramGSBusiness.obtenerValor(FinalParamGSEnum.LUCENE_INCIDENCIA_URL);
            if (!StringUtils.isBlank(stringPath)) {
                return Paths.get(stringPath);
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    private void indexIncidenceList(File pathDirectory, IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness,
            List<IncidenciasPasosSPDTO> listadoIndexar) throws IOException, BusinessException {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory.toPath())) {

            try (IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {
                int contador = 100;
                for (int i = 0, max = listadoIndexar.size(); i < max; i++) {
                    if (i != 0 && i % 100 == 0) {
                        incidenciasPasosSPBusiness.loadExtraData(listadoIndexar, contador, contador + 100);
                        contador += 100;
                    }
                    indexIncidence(indexWriter, listadoIndexar.get(i));
                }
            }
        }
    }

    private void indexIncidence(IndexWriter indexWriter, IncidenciasPasosSPDTO incidencia) {
        try {
            Document document = LuceneParserIncidence.get.documentFromIncidence(incidencia);
            indexWriter.addDocument(document);
        } catch (Exception e) {
            logger.error("Index incidence: Error al procesar la incidencia " + incidencia.getIncidencia().getId(), e);
        }
    }

    public List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException {

        List<IncidenciasPasosSPDTO> resultados = new ArrayList<>();

        Path file = pathDirectoryIndex();

        if (file != null) {
            try {
                try (Directory directory = FSDirectory.open(file); DirectoryReader dr = DirectoryReader.open(directory);) {

                    IndexSearcher searcher = new IndexSearcher(dr);

                    LuceneQuery incidenceQuery = LuceneParserIncidence.get.queryFromIncidence(incidence);

                    // StandardAnalyzer
                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(
                            // IncidenciaFieldsLuceneDocument.valuesAsString()
                            incidenceQuery.getFields().toArray(new String[] {}), new ClassicAnalyzer());
                    queryParser.setAllowLeadingWildcard(true);

                    Query query = queryParser.parse(incidenceQuery.getQueryString());
                    TopDocs topDocs = searcher.search(query, Integer.MAX_VALUE,
                            new Sort(new SortField(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name(), Type.STRING, true),
                                    new SortField(IncidenciaFieldsLuceneDocument.ID.name(), Type.LONG, true)));

                    ScoreDoc[] hits = topDocs.scoreDocs;
                    for (int i = 0; i < hits.length; i++) {
                        int docId = hits[i].doc;
                        Document d = searcher.doc(docId);
                        resultados.add(LuceneParserIncidence.get.incidenceFromDocument(d));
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
        return resultados;

    }

    @Override
    public List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO queryDTO) throws RuleException, BusinessException {
        return this.search(queryDTO, IncidenciaFieldsLuceneDocument.valuesAsString());
    }

    @Override
    public List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO queryDTO, String[] fields) throws RuleException, BusinessException {
        List<IncidenciasPasosSPDTO> resultados = new ArrayList<>();

        Path file = pathDirectoryIndex();
        // comprobamos q existe indice
        if (file != null) {
            // comprobamos que se ha informado una query string
            if (queryDTO != null && !StringUtils.isBlank(queryDTO.getQueryString())) {
                try {
                    try (Directory directory = FSDirectory.open(file); DirectoryReader dr = DirectoryReader.open(directory);) {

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
                            resultados.add(LuceneParserIncidence.get.incidenceFromDocument(d));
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
        } else {
            logger.warn("Cuidado ---- No existe indice ---, sin indice la busqueda no funciona.");
        }
        return resultados;
    }

    @Override
    public void createDocument(IncidenciasPasosSPDTO incidence) {

        if (isActive()) {
            Path pathDirectory = pathDirectoryIndex();
            if (pathDirectory != null) {
                try {
                    executor.execute(new CreateIncidenceLuceneRunnableImpl(pathDirectory, getEntity(incidence)));
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    private boolean isActive() {
        try {
            return !StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.LUCENE_INCIDENCIA_URL));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return false;
    }

    private IncidenciasPasosSPDTO getEntity(IncidenciasPasosSPDTO incidence) throws BusinessException, RuleException {
        List<IncidenciasPasosSPDTO> list = incidenciasPasosSPBusiness.find(new IncidenciasPasosSPDTO(incidence.getIncidencia().getId()));
        incidenciasPasosSPBusiness.loadExtraData(list, 0, 1);
        return list.get(0);
    }

    @Override
    public void updateDocument(IncidenciasPasosSPDTO incidence) {

        if (isActive()) {
            Path pathDirectory = pathDirectoryIndex();
            if (pathDirectory != null) {
                try {
                    executor.execute(new UpdateIncidenceLuceneRunnableImpl(pathDirectory, getEntity(incidence)));
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void deleteDocument(IncidenciasPasosSPDTO incidence) {
        if (isActive()) {
            Path pathDirectory = pathDirectoryIndex();
            if (pathDirectory != null) {
                try {
                    executor.execute(new DeleteIncidenceLuceneRunnableImpl(pathDirectory, getEntity(incidence)));
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }
}
