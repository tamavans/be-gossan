package es.gossan.be.core.utils;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import org.apache.commons.lang3.StringUtils;

import es.gossan.kernel.core.utils.IUtilsMessages;

public enum UtilsMessagesEnum implements IUtilsMessages {
    es(new Locale("es", "ES")),

    en(Locale.ENGLISH),

    cat(new Locale("ca", "ES"));

    private static final String MESSAGE_FILE = "es.gossan.kernel.lang.messages";
    private static final String ERROR_FILE = "es.gossan.kernel.lang.error";

    private ResourceBundle messages;
    private ResourceBundle errors;

    private UtilsMessagesEnum(Locale locale) {
        messages = ResourceBundle.getBundle(MESSAGE_FILE, locale);
        errors = ResourceBundle.getBundle(ERROR_FILE, locale);
    }

    /**
     * Messages. Devuelve el valor de la clave. Usa el locale de la vista actual.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getMessage(String key) {
        return getText(messages, key);
    }

    /**
     * Messages. Devuelve el valor de la clave. Usa el locale de la vista actual.
     * 
     * Formatea el texto del properties con los parametros informados.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getMessage(String key, Object... params) {
        return MessageFormat.format(getText(messages, key), params);
    }

    public String getMessageLocale(String locale, String key, Object... params) {
        return MessageFormat.format(getText(messages, key), params);
    }

    /**
     * Error. Devuelve el valor de la clave. messages. Usa el locale de la vista actual.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getError(String key, Object... params) {
        if (params != null && params.length > 0) {
            return MessageFormat.format(getText(errors, key), params);
        } else {
            return getText(errors, key);
        }
    }

    /**
     * busca el elemento en el resource, si la clave no es valida devuelve null. Usa el locale de la vista actual.
     * 
     * @param rb
     *            archivo
     * @param key
     *            indice del properties
     * @return texto
     */
    public final String getText(ResourceBundle rb, String key) {
        if (!StringUtils.isBlank(key) && rb.containsKey(key)) {
            return rb.getString(key);
        } else {
            return null;
        }
    }

    public static UtilsMessagesEnum inverse(String locale) {
        if (locale != null)
            for (UtilsMessagesEnum u : UtilsMessagesEnum.values())
                if (u.name().equalsIgnoreCase(locale))
                    return u;

        return UtilsMessagesEnum.es;
    }

}