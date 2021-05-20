package es.gossan.core.spring;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.mail.MailDTO;

public class Asdf {

    public static void main(String[] args) {
        MailDTO mail = new MailDTO();
        mail.setSubject("Error Baja Abonado");
        mail.setMails(Collections.singletonList("jmsanchez@gossan.es"));
        mail.setTemplate("notificacion_generico.vm");
        Map<String, Object> params = new HashMap<>();
        mail.setParamsTemplate(params);

        Map<String, Object> values = new HashMap<>();
        values.put("Abonado", 32165);
        values.put("Identificador: ", "999888777");
        values.put("Error", "error asfd as fas das as dfa sdf asf asdf as dfas dfasdf asd fa sdf asdfasdf asdf asd fads fasdf asdfasdf"
                + "asdfasdfasdf" + " asdfas \n asdf asdf asdfa sdfasdfasdfasdf");
        values.entrySet();

        params.put("values", values);
        params.put("title", "Error comunicación con Atenea");

        try {
            System.out.println(new ObjectMapper().writeValueAsString(mail));
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}
