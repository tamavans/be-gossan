package es.gossan.be.app.re.informes.business;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;

public enum ReportingParserFacade {
    instance;

    private static Logger logger = Logger.getLogger(ReportingParserFacade.class);
    private static final String JASPER_ROOT = "jasperReport";

    public IReportingParser getParser(final InputStream is, String locale) {
        if (isJasper(is)) {
            return new JasperReportsParser(is, locale);
        } else {
            return new DataVisionParser(is);
        }
    }

    public IReportingParser getParser(final File f, String locale) {
        try (InputStream is = new FileInputStream(f)) {
            if (isJasper(is)) {
                return new JasperReportsParser(is, locale);
            } else {
                return new DataVisionParser(is);
            }
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    public IReportingParser getParser(final InputStream is, String locale, boolean jasper) {
        if (jasper) {
            return new JasperReportsParser(is, locale);
        } else {
            return new DataVisionParser(is);
        }

    }

    // De momento solo trabajamos con datavision y jasper no será necesario más que saber si es jasperreport
    private boolean isJasper(final InputStream is) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            if (is.markSupported()) {
                is.reset();
            }
            Document doc = db.parse(is);
            return StringUtils.equalsIgnoreCase(doc.getDocumentElement().getNodeName(), JASPER_ROOT);
        } catch (Exception e) {
            return false;
        }
    }

}
