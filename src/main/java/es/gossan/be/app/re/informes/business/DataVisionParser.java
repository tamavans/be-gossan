package es.gossan.be.app.re.informes.business;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import jimm.datavision.Parameter;
import jimm.datavision.Report;
import jimm.datavision.layout.CharSepLE;
import jimm.datavision.layout.excel.ExcelLE;
import jimm.datavision.layout.pdf.PDFLE;

public class DataVisionParser implements IReportingParser {

    private static final Logger logger = Logger.getLogger(DataVisionParser.class);
    private InputStream istream;

    public DataVisionParser(InputStream is) {
        this.istream = is;
    }

    /**
     * @param istream
     * @throws ParserConfigurationException
     * @throws SAXException
     * @throws IOException
     */
    public List<FieldItemDTO> parserData() throws ReportingException {
        return parserData("parameters");
    }

    /**
     * @param istream
     * @throws ParserConfigurationException
     * @throws SAXException
     * @throws IOException
     */
    public List<FieldItemDTO> parserControl() throws ReportingException {
        return parserData("control");
    }

    public String parserQuery() throws ReportingException {
        String query = "";

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = null;
        Document doc = null;

        try {
            db = dbf.newDocumentBuilder();
            if (istream.markSupported()) {
                istream.reset();
            }
            doc = db.parse(istream);

            NodeList nLista = doc.getDocumentElement().getElementsByTagName("query");

            for (int i = 0; i < nLista.getLength(); i++) {
                query = nLista.item(i).getTextContent();
            }
        } catch (ParserConfigurationException e) {
            throw new ReportingException(e.getMessage(), e);
        } catch (SAXException e) {
            throw new ReportingException(e.getMessage(), e);
        } catch (IOException e) {
            throw new ReportingException(e.getMessage(), e);
        }
        return query;

    }

    /**
     * @param istream
     * @throws ParserConfigurationException
     * @throws SAXException
     * @throws IOException
     */
    public List<FieldItemDTO> parserData(String nodeParam) throws ReportingException {
        String type = "";
        String defecto = "";
        NamedNodeMap valRetorno = null;
        NodeList nListaDetail = null;
        NodeList nodeDef = null;
        NodeList nodeDefData = null;

        FieldItemDTO item = null;
        List<FieldItemDTO> datos = null;

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = null;
        Document doc = null;

        try {
            db = dbf.newDocumentBuilder();
            if (istream.markSupported()) {
                istream.reset();
            }
            doc = db.parse(istream);

            NodeList nLista = doc.getDocumentElement().getElementsByTagName(nodeParam);

            datos = new ArrayList<FieldItemDTO>();

            // listado de parameters
            for (int i = 0; i < nLista.getLength(); i++) {

                nListaDetail = nLista.item(i).getChildNodes();

                // listado de parameter
                for (int j = 0; j < nListaDetail.getLength(); j++) {

                    if (nListaDetail.item(j).hasAttributes()) {

                        item = new FieldItemDTO();

                        defecto = null; // Valor por defecto.
                        nodeDef = nListaDetail.item(j).getChildNodes();
                        for (int k = 0; k < nodeDef.getLength(); k++) {
                            if (StringUtils.equalsIgnoreCase(nodeDef.item(k).getNodeName(), "default")) {
                                nodeDefData = nodeDef.item(k).getChildNodes();
                                for (int jk1 = 0; jk1 < nodeDefData.getLength(); jk1++) {
                                    defecto = nodeDefData.item(jk1).getNodeValue();
                                }
                            }
                        }
                        item.setValue(defecto);

                        // Atributos
                        valRetorno = nListaDetail.item(j).getAttributes();

                        for (int z = 0; z < valRetorno.getLength(); z++) {
                            if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "id")) {
                                item.setId(valRetorno.item(z).getNodeValue());
                            }
                            if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "type")) {
                                type = valRetorno.item(z).getNodeValue();
                            }
                            if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "name")) {
                                item.setName(valRetorno.item(z).getNodeValue());
                            }
                            if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "question")) {
                                item.setLabel(valRetorno.item(z).getNodeValue());
                            }
                            // miramos si tiene dafault
                            // por ahora no se implementarlo,
                        }

                        if (!StringUtils.isBlank(type)) {
                            if (StringUtils.equalsIgnoreCase(type, "string") || StringUtils.equalsIgnoreCase(type, "text")) {
                                // 0= texto, 1 = Entero, 2= Decimal, 3 = Fecha, 4 = bool 5 = combo
                                item.setMode(FieldTypeParser.TEXTO.ordinal());
                            } else {
                                if (StringUtils.equalsIgnoreCase(type, "numeric")) {
                                    item.setMode(FieldTypeParser.DECIMAL.ordinal());
                                } else {
                                    if (StringUtils.equalsIgnoreCase(type, "boolean")) {
                                        item.setMode(FieldTypeParser.BOOL.ordinal());
                                    } else {
                                        if (StringUtils.equalsIgnoreCase(type, "date")) {
                                            item.setMode(FieldTypeParser.FECHA.ordinal());
                                        }
                                    }
                                }
                            }
                        }

                        if (StringUtils.equalsIgnoreCase("CODPERIODO", item.getName())
                                || StringUtils.equalsIgnoreCase("COD_PERIODO", item.getName())) {
                            item.setMode(FieldTypeParser.COMBO.ordinal());
                        }
                        // fin de si atributos

                        datos.add(item);
                    }
                }
            }
        } catch (ParserConfigurationException e) {
            throw new ReportingException(e.getMessage(), e);
        } catch (SAXException e) {
            throw new ReportingException(e.getMessage(), e);
        } catch (IOException e) {
            throw new ReportingException(e.getMessage(), e);
        }
        return datos;
    }

    @Override
    public byte[] generar(Connection conn, TipoReportingEnum tipo, List<FieldItemDTO> params) throws ReportingException {
        Report report = null;
        ByteArrayOutputStream ops = null;

        if (conn != null && tipo != null) {
            report = new Report();
            try {
                report.setDatabaseConnection(conn);

                if (istream.markSupported()) {
                    istream.reset();
                }
                report.read(new InputSource(istream));
                ops = new ByteArrayOutputStream();
                switch (tipo) {
                    case PDF:
                        report.setLayoutEngine(new PDFLE(ops));
                        break;
                    case EXCEL:
                        report.setLayoutEngine(new ExcelLE(ops, true));
                        break;
                    case CSV:
                        report.setLayoutEngine(new CharSepLE(new PrintWriter(ops), ';'));
                        break;
                    default:
                        throw new ReportingException("Tipo no valdio", new Exception("Tipo no especificado"));
                }

                report.parametersSetManually(true);
                if (params != null && !params.isEmpty()) {
                    Parameter paux = null;
                    long id = 0;
                    for (FieldItemDTO item : params) {
                        try {
                            id = Long.parseLong(item.getId());
                            paux = report.findParameter(id);
                            if (paux != null) {
                                paux.setValue(0, item.getValue());
                            }
                        } catch (NumberFormatException nfe) {
                            logger.warn("Error al parametrizar el informe", nfe);
                        }
                    }
                }

                report.runReport();
            } catch (SQLException e) {
                throw new ReportingException(e.getMessage(), e);
            } catch (IOException e) {
                throw new ReportingException(e.getMessage(), e);
            } catch (Exception e) {
                throw new ReportingException(e.getMessage(), e);
            }
        }

        if (ops != null && ops.size() > 0) {
            return ops.toByteArray();
        } else {
            return null;
        }
    }
}
