package es.gossan.be.app.co.cobros.devoluciones.business;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.co.cobros.ContextoDevolucionDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.core.WrapperDTO;

public class LectorSEPAXML {

    private static Logger logger = Logger.getLogger(LectorSEPAXML.class);

    private Date fechaDevolucion;
    private List<WrapperDTO<String, String>> tokensNFactura;
    private String fileName;
    private String prefixCodRemesa;
    private Boolean validateCodRemesa;
    private Boolean validateRefereciaSEPA;
    private InputStream xmlStream;

    public LectorSEPAXML(String fileName, InputStream xmlStream, List<WrapperDTO<String, String>> tokensNFactura, Date fechaDevolucion,
            Boolean validateCodRemesa, Boolean validateRefereciaSEPA, String prefixCodRemesa) {
        this.fileName = fileName;
        this.xmlStream = xmlStream;
        this.tokensNFactura = tokensNFactura;
        this.fechaDevolucion = fechaDevolucion;
        this.validateCodRemesa = validateCodRemesa;
        this.validateRefereciaSEPA = validateRefereciaSEPA;
        this.prefixCodRemesa = prefixCodRemesa;
    }

    public List<DevolucionDTO> leerDevoluciones()
            throws ParserConfigurationException, XPathExpressionException, ParseException, IOException, SAXException {
        List<DevolucionDTO> devoluciones = null;

        // tokens para buscar

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(xmlStream);
        doc.normalize();
        XPath xPath = XPathFactory.newInstance().newXPath();

        Long codRemesa = null;
        String sremesa = null;
        try {
            sremesa = xPath.compile("//Document/CstmrPmtStsRpt/OrgnlGrpInfAndSts/OrgnlMsgId").evaluate(doc);
            if (StringUtils.isNotBlank(prefixCodRemesa)) {
                sremesa = StringUtils.substringAfter(sremesa, prefixCodRemesa);
                try {
                    codRemesa = Long.parseLong(sremesa);
                } catch (Exception ex) {
                    logger.warn(ex.getMessage());
                    if (!StringUtils.isBlank(sremesa)) {
                        try {
                            codRemesa = Long.parseLong(StringUtils.substring(sremesa, 1));
                        } catch (Exception e) {
                            logger.warn(e.getMessage());
                        }
                    }
                }
            } else {
                codRemesa = Long.parseLong(sremesa);
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage());
            if (!StringUtils.isBlank(sremesa)) {
                try {
                    codRemesa = Long.parseLong(StringUtils.substring(sremesa, 10));
                } catch (Exception e) {
                    logger.warn(e.getMessage());
                }
            }
        }

        ContextoDevolucionDTO contexto = new ContextoDevolucionDTO(fileName, validateCodRemesa, validateRefereciaSEPA);
        NodeList nodeList = (NodeList) xPath.compile("//Document/CstmrPmtStsRpt/OrgnlPmtInfAndSts/TxInfAndSts").evaluate(doc, XPathConstants.NODESET);
        if (nodeList != null && nodeList.getLength() > 0) {

            Node node = null;
            DevolucionDTO item = null;
            devoluciones = new ArrayList<DevolucionDTO>();

            Date fechaSEPA = fechaDevolucion;
            if (fechaSEPA == null) {
                fechaSEPA = new SimpleDateFormat("yyyy-MM-dd").parse(xPath.compile("//Document/CstmrPmtStsRpt/GrpHdr/CreDtTm").evaluate(doc));
            }

            for (int i = 0; i < nodeList.getLength(); i++) {
                node = nodeList.item(i);
                item = new DevolucionDTO();
                item.setMotivo(xPath.compile("./StsRsnInf/Rsn/Cd").evaluate(node));
                item.setRefInterna(xPath.compile("./OrgnlEndToEndId").evaluate(node));
                item.setNombre(xPath.compile("./OrgnlTxRef/Dbtr/Nm").evaluate(node));
                item.setNumFactura(recuperarNumFactura(xPath.compile("./OrgnlTxRef/RmtInf/Ustrd").evaluate(node)));
                item.setMandato(xPath.compile("./OrgnlTxRef/MndtRltdInf/MndtId").evaluate(node));
                item.setIban(xPath.compile("./OrgnlTxRef/DbtrAcct/Id/IBAN").evaluate(node));
                item.setFecha(fechaSEPA);
                item.setContexto(contexto);
                item.setCodRemesa(codRemesa);
                devoluciones.add(item);
            }

        }

        return devoluciones;
    }

    private String recuperarNumFactura(final String concepto) {
        String numFactura = "";
        try {
            numFactura = StringUtils.trim(StringUtils.substringBetween(concepto, "FACT. NUM:", "FECHA"));
        } catch (Exception ex) {
            logger.error(ex.getMessage() + ": " + String.valueOf(concepto), ex);
        }

        if (StringUtils.isBlank(numFactura)) {
            if (!tokensNFactura.isEmpty()) {
                for (WrapperDTO<String, String> e : tokensNFactura) {
                    try {
                        numFactura = StringUtils.trim(StringUtils.substringBetween(concepto, e.getDto(), e.getValue()));
                        if (!StringUtils.isBlank(numFactura)) {
                            break;
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage() + ": " + String.valueOf(concepto), ex);
                    }
                }
            }

            if (StringUtils.isBlank(numFactura)) {
                try {
                    numFactura = StringUtils.trim(StringUtils.substringBetween(concepto, "FACT:", "-"));
                } catch (Exception ex) {
                    logger.error(ex.getMessage() + ": " + String.valueOf(concepto), ex);
                    numFactura = null;
                }
            }

        }

        return !StringUtils.isBlank(numFactura) ? numFactura : concepto;
    }

    static class LectorSEPAXMLBuilder {
        private Date fechaDevolucion;
        private List<WrapperDTO<String, String>> tokensNFactura;
        private String fileName;
        private String prefixCodRemesa;
        private InputStream xmlStream;
        private Boolean validateCodRemesa;
        private Boolean validateRefereciaSEPA;

        public LectorSEPAXMLBuilder() {
        }

        public LectorSEPAXMLBuilder fechaDevolucion(Date fechaDevolucion) {
            this.fechaDevolucion = fechaDevolucion;
            return this;
        }

        public LectorSEPAXMLBuilder tokensNFactura(List<WrapperDTO<String, String>> tokensNFactura) {
            this.tokensNFactura = tokensNFactura;
            return this;
        }

        public LectorSEPAXMLBuilder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public LectorSEPAXMLBuilder xmlStream(InputStream xmlStream) {
            this.xmlStream = xmlStream;
            return this;
        }

        public LectorSEPAXMLBuilder validateCodRemesa(Boolean validateCodRemesa) {
            this.validateCodRemesa = validateCodRemesa;
            return this;
        }

        public LectorSEPAXMLBuilder validateRefereciaSEPA(Boolean validateRefereciaSEPA) {
            this.validateRefereciaSEPA = validateRefereciaSEPA;
            return this;
        }

        public LectorSEPAXMLBuilder prefixCodRemesa(String prefixCodRemesa) {
            this.prefixCodRemesa = prefixCodRemesa;
            return this;
        }

        public LectorSEPAXML build() {
            return new LectorSEPAXML(fileName, xmlStream, tokensNFactura, fechaDevolucion, validateCodRemesa, validateRefereciaSEPA, prefixCodRemesa);
        }

    }
}
