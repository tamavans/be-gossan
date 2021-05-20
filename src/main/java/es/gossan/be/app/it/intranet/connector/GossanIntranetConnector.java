package es.gossan.be.app.it.intranet.connector;

import java.util.Collections;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import es.gossan.common.utils.Constantes;

public class GossanIntranetConnector {

    // private Logger logger = Logger.getLogger(GossanIntranetConnector.class);

    private final String url;
    private final String token;
    private final String datasource;

    public GossanIntranetConnector(String url, String token, String datasource) {
        this.url = url;
        this.token = token;
        this.datasource = datasource;
    }

    public HttpHeaders header() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add(Constantes.Header.TOKEN_ID_INTRANET, this.token);
        return headers;
    }

    public String urlService() {
        return this.url;
    }

    public String datasourceService() {
        return this.datasource;
    }
}
