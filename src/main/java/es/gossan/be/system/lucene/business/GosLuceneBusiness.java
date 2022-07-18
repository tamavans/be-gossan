package es.gossan.be.system.lucene.business;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.CorruptIndexException;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.apache.lucene.store.LockObtainFailedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.lucene.mapper.IndexClienteCCMapper;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.lucene.GosLuCliente;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;

@Component("gosLuceneBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GosLuceneBusiness implements IGosLuceneBusiness, Serializable {

    private static final String TOKEN_FUZZY = "~";

    /**
     * serial uid
     */
    private static final long serialVersionUID = -548731251320337753L;

    private static final Logger logger = Logger.getLogger(GosLuceneBusiness.class);

    private static final int MAX_HITS = 200;

    private static final Executor executor = Executors.newSingleThreadExecutor();

    private static String[] notFuzzyToken = new String[] { "AND", "OR", "NOT" };
    static {
        Arrays.sort(notFuzzyToken);
    }

    @Autowired(required = true)
    private IUtilsMessages utilsMessages;
    @Autowired(required = true)
    private IParamGSBusiness paramGSBusiness;
    @Autowired(required = true)
    @Qualifier("indexClienteCCDAO")
    private IndexClienteCCMapper dao;

    @Override
    public void indexar() throws BusinessException {

        synchronized (GosLuceneBusiness.class) {

            List<ClienteCCDTO> clientes = getForIndex();
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                File directorio = new File(param.getValor());

                if (directorio.exists()) {
                    // borramos el indice existente, vamos a crear uno nuevo.
                    for (File oldIndice : directorio.listFiles()) {
                        oldIndice.delete();
                    }
                } else {
                    directorio.mkdirs();
                }
                indexar(directorio, clientes);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se encontró la ruta al fichero");
            }
        }
    }

    private List<ClienteCCDTO> getForIndex() throws BusinessException {

        List<ClienteCCDTO> list = null;
        try {
            list = dao.getForIndex(new ClienteCCDTO());
            if (list != null && !list.isEmpty()) {
                for (ClienteCCDTO item : list) {
                    addRelationsInfo(item);
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

        return list;
    }

    private void addRelationsInfo(ClienteCCDTO cliente) throws GossanMapperException, SQLException {
        ClienteCCDTO filterCodCliente = new ClienteCCDTO(cliente.getId());

        cliente.setDirecciones(dao.findToIndex(new DireccionClienteCCDTO(filterCodCliente, null)));

        // recuperamos los atributos.
        IVStocksAtributosCCDTO stockFilter = new IVStocksAtributosCCDTO();
        stockFilter.setCliente(filterCodCliente.getId());
        cliente.setArticulos(dao.findArtiCliAttIndex(stockFilter));

        // abonado txtterminal
        cliente.setAbonados(dao.getAbonadoForIndex(filterCodCliente));

        // referencia, numero de serie
        cliente.setArticulosAbonados(dao.getRefSerieForIndex(filterCodCliente));
    }

    private void indexar(File indexDir, List<ClienteCCDTO> clientes) throws BusinessException {
        IndexWriterConfig indexWriterConfig = new IndexWriterConfig(new SimpleAnalyzer());
        IndexWriter indexWriter = null;
        Directory d = null;
        try {
            logger.info("Comienza la indexación del sistema");
            d = FSDirectory.open(indexDir.toPath());
            indexWriter = new IndexWriter(d, indexWriterConfig);

            int indexedDocumentCount = indexDocsClientes(indexWriter, clientes);

            logger.info("Se han indexado: " + indexedDocumentCount + " registros de clientes");
        } catch (CorruptIndexException e) {
            logger.error(e.getMessage(), e);
        } catch (LockObtainFailedException e) {
            logger.error(e.getMessage(), e);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        } finally {
            if (indexWriter != null) {
                try {
                    indexWriter.close();
                } catch (IOException e) {
                    logger.error(e);
                }
            }
            if (d != null) {
                try {
                    d.close();
                } catch (IOException e) {
                    logger.error(e);
                }
            }

        }
    }

    private int indexDocsClientes(IndexWriter writer, List<ClienteCCDTO> clientes) throws CorruptIndexException, IOException {
        int i = 0;
        Document document = null;
        if (clientes != null && !clientes.isEmpty()) {
            for (ClienteCCDTO item : clientes) {
                try {
                    document = LuceneParserCustomer.get.documentFrom(item);
                    writer.addDocument(document);
                } catch (CorruptIndexException e) {
                    throw e;
                } catch (IOException e) {
                    throw e;
                } catch (Exception ex) {
                    // intentamos seguir a pesar del error.
                    logger.error(ex.getMessage(), ex);
                    if (item != null) {
                        logger.error(UtilsEnum.instance.toStringObject(item));
                    }
                    i--; // le restamos el que le suma por q no se escribe registro.
                }
                i++;
            }
        }
        return i;
    }

    public void indexarCliente(ClienteCCDTO cliente) {
        Path pathDirectory = pathDirectoryIndex();
        if (pathDirectory != null) {
            try {
                executor.execute(new CreateCustomerLuceneRunnableImpl(pathDirectory, getForIndex(cliente.getId())));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private Path pathDirectoryIndex() {
        try {
            String lucenePath = paramGSBusiness.obtenerValor(FinalParamGSEnum.LUCENE_URL);
            if (!StringUtils.isBlank(lucenePath)) {
                return Paths.get(paramGSBusiness.obtenerValor(FinalParamGSEnum.LUCENE_URL));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    private ClienteCCDTO getForIndex(long codCliente) throws BusinessException {
        ClienteCCDTO cliente = null;
        try {
            List<ClienteCCDTO> list = dao.getForIndex(new ClienteCCDTO(codCliente));
            if (list != null && !list.isEmpty()) {
                cliente = list.get(0);
                addRelationsInfo(cliente);
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

        return cliente;
    }

    /***
     * Actualiza el documento cliente
     * 
     * @param cliente
     */
    public void indexarClienteModificado(ClienteCCDTO cliente) {
        Path pathDirectory = pathDirectoryIndex();
        if (pathDirectory != null) {
            try {
                executor.execute(new UpdateCustomerLuceneRunnableImpl(pathDirectory, getForIndex(cliente.getId())));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }

    }

    @Override
    public void eliminarCliente(long codCliente) {
        Path pathDirectory = pathDirectoryIndex();
        if (pathDirectory != null) {
            try {
                executor.execute(new DeleteCustomerLuceneRunnableImpl(pathDirectory, codCliente));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    @Override
    public List<GosLuceneDataDTO> search(GosLuceneQueryDTO queryDTO) throws RuleException, BusinessException {
        return this.search(queryDTO, GosLuCliente.toArray());
    }

    @Override
    public List<GosLuceneDataDTO> search(GosLuceneQueryDTO queryDTO, String[] fields) throws RuleException, BusinessException {

        File file = null;
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_URL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            file = new File(param.getValor());
        }
        param = null;

        List<GosLuceneDataDTO> resultados = new ArrayList<>();

        // comprobamos q existe indice
        if (file != null && file.exists() && file.isDirectory()) {
            // comprobamos que se ha informado una query string
            if (queryDTO != null && !StringUtils.isBlank(queryDTO.getQueryString())) {
                try {
                    Directory directory = FSDirectory.open(file.toPath());
                    DirectoryReader dr = DirectoryReader.open(directory);
                    IndexSearcher searcher = new IndexSearcher(dr);

                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(fields, new ClassicAnalyzer());
                    queryParser.setAllowLeadingWildcard(true);

                    int limit = MAX_HITS;

                    if (queryDTO.getQueryLimit() != null) {
                        limit = queryDTO.getQueryLimit();
                    }

                    // FuzzyQuery

                    // queryParser.setPhraseSlop(0);
                    // queryParser.setLowercaseExpandedTerms(true);
                    Query query = queryParser.parse(queryDTO.getQueryString());

                    TopDocs topDocs = searcher.search(query, limit);

                    ScoreDoc[] hits = topDocs.scoreDocs;

                    logger.debug(hits.length + " Record(s) Found");
                    if (hits.length == 0 && queryDTO.isActiveFuzzySearch()) {
                        logger.debug("fuzzy search active!");
                        String[] token = queryDTO.getQueryString().split(" ");
                        String queryString = "";
                        if (token != null && token.length > 0) {
                            for (String item : token) {
                                if (isFuzzyToken(item))
                                    queryString += " " + item + TOKEN_FUZZY;
                            }

                            if (!StringUtils.isBlank(queryString)) {
                                query = queryParser.parse(queryString);

                                topDocs = searcher.search(query, limit);
                                hits = topDocs.scoreDocs;
                                logger.debug(hits.length + " Record(s) Found");
                            } else {
                                logger.debug("queryString is blank");
                            }
                        }
                    }

                    for (int i = 0; i < hits.length; i++) {
                        int docId = hits[i].doc;
                        Document d = searcher.doc(docId);
                        // if (StringUtils.equalsIgnoreCase(GosLuDocumentEnum.CLIENTE.name(), d.get(GosLuDocumentEnum.class.getSimpleName()))) {
                        resultados.add(new GosLuceneDataDTO(LuceneParserCustomer.get.customerFrom(d)));
                        // }
                    }

                    dr.close();
                    directory.close();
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
            if (file == null)
                logger.error("file is null");
            else
                logger.error("file: " + file.getAbsoluteFile());
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No existe el índice");
        }
        return resultados;
    }

    private boolean isFuzzyToken(String token) {
        return token.matches("\\w+:{0,1}\\w+") && Arrays.binarySearch(notFuzzyToken, token.toUpperCase()) < 0;
    }

}