package es.gossan.be.test.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.gossan.common.dto.app.ge.query.ResultadosQuery;

public enum ResultadosQueryTestDataHelper {

    BUILD;

    public ResultadosQuery createValidResultadosQuery() {
        ResultadosQuery result = new ResultadosQuery();

        Map<String, Object> value = new HashMap<>();

        value.put("COD_PERIODO", "10222");
        value.put("TIPO_IMPORTE", "1");
        value.put("IMPORTE", 20D);
        value.put("COD_FORMAPAGO", 1L);
        value.put("COD_CAT_CLIENTE", "0");

        List<Map<String, Object>> values = new ArrayList<>();
        values.add(value);
        result.setValue(values);

        return result;
    }

}
