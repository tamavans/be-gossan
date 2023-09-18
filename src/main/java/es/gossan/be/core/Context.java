package es.gossan.be.core;

import java.util.Map;
import java.util.TreeMap;

public enum Context {
    app;

    private Map<String, Object> atributes = new TreeMap<>();

    /**
     * Estable el valor para un atributo, si existe lo reemplaza. Devuelve el valor anterior del atributo si éste ya existía.
     * 
     * @param name
     * @param object
     * @return
     */
    public Object setAttribute(String name, Object object) {
        return atributes.put(name, object);
    }

    /**
     * Devuelve el atributo indicado o null si no existe.
     * 
     * @param name
     * @return
     */
    public Object getAttribute(String name) {
        return atributes.get(name);
    }

    /**
     * Elimina y devuelve el atributo, si no existe el atributo devuelve nulo.
     * 
     * @param name
     * @return
     */
    public Object deteteAttribute(String name) {
        return atributes.remove(name);
    }
}
