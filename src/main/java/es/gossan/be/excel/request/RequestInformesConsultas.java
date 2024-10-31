package es.gossan.be.excel.request;

import es.gossan.be.excel.parser.ParserInformesConsultas;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.kernel.excel.RequestExcel;

public class RequestInformesConsultas extends RequestExcel {

    private ResultadosQuery results;

    public RequestInformesConsultas() {
        this.setParser(new ParserInformesConsultas());
    }

    public ResultadosQuery getResults() {
        return results;
    }

    public void setResults(ResultadosQuery results) {
        this.results = results;
    }
}
