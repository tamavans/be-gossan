package es.gossan.be.sepa.adapters;

import java.text.SimpleDateFormat;
import java.util.Date;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class DateHourSEPAAdapter extends XmlAdapter<String, Date> {

    private static final String FORMATTER = "yyyy-MM-dd'T'HH:mm:ss";

    private SimpleDateFormat df = null;

    public DateHourSEPAAdapter() {
        df = new SimpleDateFormat(FORMATTER);
    }

    @Override
    public Date unmarshal(String v) throws Exception {
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se a implementado esta funcionalidad");
    }

    @Override
    public String marshal(Date v) throws Exception {
        if (v == null)
            return "";
        return df.format(v);
    }

}
