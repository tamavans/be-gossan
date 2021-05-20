package es.gossan.be.system.lucene.business;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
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
import org.apache.lucene.util.Version;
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
import es.gossan.be.system.param.business.ParamGSBusiness;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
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

    private static String[] notFuzzyToken = new String[] { "AND", "OR", "NOT" };
    static {
        Arrays.sort(notFuzzyToken);
    }

    @Autowired(required = true)
    private IUtilsMessages utilsMessages;
    @Autowired(required = true)
    private ParamGSBusiness paramGSBusiness;
    @Autowired(required = true)
    @Qualifier("indexClienteCCDAO")
    private IndexClienteCCMapper dao;

    @Override
    public void indexar() throws BusinessException {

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
        IndexWriterConfig indexWriterConfig = new IndexWriterConfig(Version.LUCENE_41, new SimpleAnalyzer(Version.LUCENE_41));
        IndexWriter indexWriter = null;
        Directory d = null;
        try {
            logger.info("Comienza la indexación del sistema");
            d = FSDirectory.open(indexDir);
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
                    document = crearDocumentoCliente(item);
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
        IndexWriter writer = null;
        try {

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                IndexWriterConfig indexWriterConfig = new IndexWriterConfig(Version.LUCENE_41, new SimpleAnalyzer(Version.LUCENE_41));
                logger.info("Comienza la indexación del cliente");
                // recupera la dirección del indice e intenta indexar.
                writer = new IndexWriter(FSDirectory.open(new File(param.getValor())), indexWriterConfig);

                writer.addDocument(crearDocumentoCliente(getForIndex(cliente.getId())));

                logger.info("Cliente: " + String.valueOf(cliente.getId()) + " Indexado");
            }
        } catch (CorruptIndexException e) {
            logger.error(e.getMessage(), e);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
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
     * Elimina el documento del cliente y lo crea de nuevo.
     * 
     * @param cliente
     */
    public void indexarClienteModificado(ClienteCCDTO cliente) {
        IndexWriter writer = null;
        if (cliente != null && cliente.getId() != null) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    IndexWriterConfig indexWriterConfig = new IndexWriterConfig(Version.LUCENE_41, new SimpleAnalyzer(Version.LUCENE_41));
                    logger.info("Comienza la indexación del cliente");
                    // recupera la dirección del indice e intenta indexar.
                    writer = new IndexWriter(FSDirectory.open(new File(param.getValor())), indexWriterConfig);

                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(Version.LUCENE_41,
                            new String[] { GosLuCliente.COD_CLIENTE.getValue() }, new StandardAnalyzer(Version.LUCENE_41));
                    queryParser.setPhraseSlop(0);
                    queryParser.setLowercaseExpandedTerms(true);
                    Query query = queryParser.parse(String.valueOf(cliente.getId()));
                    writer.deleteDocuments(query);

                    writer.addDocument(crearDocumentoCliente(getForIndex(cliente.getId())));
                    logger.info("Cliente: " + String.valueOf(cliente.getId()) + " Indexado");
                }
            } catch (CorruptIndexException e) {
                logger.error(e.getMessage(), e);
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            } finally {
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    /**
     * @param item
     * @return
     */
    private Document crearDocumentoCliente(ClienteCCDTO item) {
        Document document;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        document = new Document();

        document.add(new StringField(GosLuCliente.COD_CLIENTE.getValue(), String.valueOf(item.getCodCliente()), Field.Store.YES));

        document.add(
                new TextField(GosLuCliente.NOMBRE.getValue(), StringUtils.isBlank(item.getTxtNombre()) ? "" : item.getTxtNombre(), Field.Store.YES));
        document.add(new TextField(GosLuCliente.PRIMER_APELLIDO.getValue(), StringUtils.isBlank(item.getTxtApellido()) ? "" : item.getTxtApellido(),
                Field.Store.YES));
        document.add(new TextField(GosLuCliente.SEGUNDO_APELLIDO.getValue(),
                StringUtils.isBlank(item.getTxtLastApellido()) ? "" : item.getTxtLastApellido(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.EMAIL.getValue(), StringUtils.isBlank(item.getTxtEmail()) ? "" : item.getTxtEmail().toLowerCase(),
                Field.Store.YES));
        document.add(new StringField(GosLuCliente.DNI.getValue(),
                StringUtils.isBlank(item.getTxtIndfiscal()) ? "" : item.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.NIF.getValue(),
                StringUtils.isBlank(item.getTxtIndfiscal()) ? "" : item.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.CIF.getValue(),
                StringUtils.isBlank(item.getTxtIndfiscal()) ? "" : item.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.FAX.getValue(), StringUtils.isBlank(item.getTxtNumfax()) ? "" : item.getTxtNumfax().toLowerCase(),
                Field.Store.YES));
        document.add(new StringField(GosLuCliente.TELEFONO.getValue(),
                StringUtils.isBlank(item.getTxtNumtelf1()) ? "" : item.getTxtNumtelf1().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.TELEFONO_SECUNDARIO.getValue(),
                StringUtils.isBlank(item.getTxtNumtelf2()) ? "" : item.getTxtNumtelf2().toLowerCase(), Field.Store.YES));
        document.add(new TextField(GosLuCliente.OBSERVACIONES.getValue(),
                StringUtils.isBlank(item.getTxtObservaciones()) ? "" : item.getTxtObservaciones(), Field.Store.YES));
        document.add(
                new StringField(GosLuCliente.FECHA_ALTA.getValue(), item.getFecAlta() != null ? sdf.format(item.getFecAlta()) : "", Field.Store.YES));
        document.add(
                new StringField(GosLuCliente.FECHA_BAJA.getValue(), item.getFecBaja() != null ? sdf.format(item.getFecBaja()) : "", Field.Store.YES));
        document.add(
                new StringField(GosLuCliente.DOMAIN.getValue(), item.getDomain() != null ? String.valueOf(item.getDomain()) : "", Field.Store.YES));

        document.add(new StringField(GosLuCliente.COD_CLIENTE_PADRE.getValue(),
                item.getCodClienteP() != null ? String.valueOf(item.getCodClienteP()) : "", Field.Store.YES));

        if (item.getDirecciones() != null && !item.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO dircli : item.getDirecciones()) {
                if (dircli.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.INSTALACION.getValor()) {
                    document.add(new TextField(GosLuCliente.CALLE.getValue(),
                            !StringUtils.isBlank(dircli.getDireccion().getTxtFormatoCalle()) ? dircli.getDireccion().getTxtFormatoCalle() : "",
                            Field.Store.YES));
                    document.add(new StringField(GosLuCliente.COD_POSTAL.getValue(),
                            StringUtils.isBlank(dircli.getDireccion().getCodPostal()) ? "" : dircli.getDireccion().getCodPostal(), Field.Store.YES));
                }
            }
        }

        if (item.getArticulos() != null && !item.getArticulos().isEmpty()) {
            for (IVStocksAtributosCCDTO ele : item.getArticulos()) {
                document.add(new TextField(GosLuCliente.ARTICULOS.getValue(), StringUtils.isBlank(ele.getTxtAtributo()) ? "" : ele.getTxtAtributo(),
                        Field.Store.YES));
            }
        }

        if (item.getAbonados() != null && !item.getAbonados().isEmpty()) {
            for (AbonadosCCDTO ele : item.getAbonados()) {
                document.add(new StringField(GosLuCliente.TERMINAL.getValue(),
                        StringUtils.isBlank(ele.getTxtTerminal()) ? "" : ele.getTxtTerminal().toLowerCase(), Field.Store.YES));
            }
        }

        if (item.getArticulosAbonados() != null && !item.getArticulosAbonados().isEmpty()) {
            for (AbonadoArticuloCCDTO ele : item.getArticulosAbonados()) {
                if (ele != null) { // el listado puede ser null debido al mapping, solo pasará si num_serie y ref_aticulos es null
                    document.add(new StringField(GosLuCliente.NUM_SERIE.getValue(),
                            StringUtils.isBlank(ele.getNumSerie()) ? "" : ele.getNumSerie().toLowerCase(), Field.Store.YES));

                    document.add(new StringField(GosLuCliente.REF_ARTICULO.getValue(),
                            StringUtils.isBlank(ele.getRefArticulo()) ? "" : ele.getRefArticulo().toLowerCase(), Field.Store.YES));
                }
            }
        }
        // document.add(new Field(GosLuDocumentEnum.class.getSimpleName(), GosLuDocumentEnum.CLIENTE.name(), Field.Store.YES,
        // Field.Index.NOT_ANALYZED));
        return document;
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
                    Directory directory = FSDirectory.open(file);
                    DirectoryReader dr = DirectoryReader.open(directory);
                    IndexSearcher searcher = new IndexSearcher(dr);
                    // IndexSearcher searcher = new IndexSearcher(IndexReader.open(directory));
                    // Busqueda de campos clientes
                    // MultiFieldQueryParser queryParser = new MultiFieldQueryParser(Version.LUCENE_41, GosLuCliente.toArray(), new SpanishAnalyzer(
                    // Version.LUCENE_41));

                    // StandardAnalyzer
                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(Version.LUCENE_41, fields, new ClassicAnalyzer(Version.LUCENE_41));
                    queryParser.setAllowLeadingWildcard(true);

                    // FuzzyQuery

                    // queryParser.setPhraseSlop(0);
                    // queryParser.setLowercaseExpandedTerms(true);
                    Query query = queryParser.parse(queryDTO.getQueryString());

                    TopDocs topDocs = searcher.search(query, MAX_HITS);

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
                            query = queryParser.parse(queryString);

                            topDocs = searcher.search(query, MAX_HITS);
                            hits = topDocs.scoreDocs;
                            logger.debug(hits.length + " Record(s) Found");
                        }
                    }

                    for (int i = 0; i < hits.length; i++) {
                        int docId = hits[i].doc;
                        Document d = searcher.doc(docId);
                        // if (StringUtils.equalsIgnoreCase(GosLuDocumentEnum.CLIENTE.name(), d.get(GosLuDocumentEnum.class.getSimpleName()))) {
                        resultados.add(new GosLuceneDataDTO(parserDocument2Cliente(d)));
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

    private ClienteCCDTO parserDocument2Cliente(Document documento) {
        ClienteCCDTO cliente = new ClienteCCDTO();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String value = "";

        try {
            value = documento.get(GosLuCliente.COD_CLIENTE.getValue());
            cliente.setCodCliente(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (NumberFormatException nfe) {
            logger.error(nfe);
        }

        value = documento.get(GosLuCliente.CIF.getValue());
        cliente.setTxtIndfiscal(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.EMAIL.getValue());
        cliente.setTxtEmail(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.FAX.getValue());
        cliente.setTxtNumfax(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.TELEFONO.getValue());
        cliente.setTxtNumtelf1(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.TELEFONO_SECUNDARIO.getValue());
        cliente.setTxtNumtelf2(StringUtils.isBlank(value) ? null : value);
        try {
            value = documento.get(GosLuCliente.FECHA_ALTA.getValue());
            cliente.setFecAlta(StringUtils.isBlank(value) ? null : sdf.parse(value));
        } catch (Throwable e) {
            logger.error(e.getMessage(), e);
        }
        try {
            value = documento.get(GosLuCliente.FECHA_BAJA.getValue());
            cliente.setFecBaja(StringUtils.isBlank(value) ? null : sdf.parse(value));
        } catch (java.text.ParseException e) {
            logger.error(e.getMessage(), e);
        }

        value = documento.get(GosLuCliente.NOMBRE.getValue());
        cliente.setTxtNombre(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.OBSERVACIONES.getValue());
        cliente.setTxtObservaciones(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.PRIMER_APELLIDO.getValue());
        cliente.setTxtApellido(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.SEGUNDO_APELLIDO.getValue());
        cliente.setTxtLastApellido(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.DOMAIN.getValue());
        try {
            cliente.setDomain(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            cliente.setDomain(null);
        }

        value = documento.get(GosLuCliente.COD_CLIENTE_PADRE.getValue());
        try {
            cliente.setCodClienteP(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            cliente.setDomain(null);
        }

        value = documento.get(GosLuCliente.CALLE.getValue());
        if (!StringUtils.isBlank(value)) {
            cliente.setDireccion(new DireccionCCDTO());
            cliente.getDireccion().setTxtFormatoCalle(value);
            value = documento.get(GosLuCliente.COD_POSTAL.getValue());
            if (!StringUtils.isBlank(value)) {
                cliente.getDireccion().setCodPostal(value);
            }
        }

        return cliente;
    }

}