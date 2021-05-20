package es.gossan.be.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.util.CollectionUtils;

public class SystemConfig {

    private static final String CONFIG_FILE = "be_app.properties";
    private static final Logger logger = Logger.getLogger(SystemConfig.class);

    private final Map<String, String> customer = new HashMap<String, String>();

    public SystemConfig() {
        InputStream is = null;
        try {
            Properties properties = new Properties();
            is = this.getClass().getResourceAsStream("be_app.properties");
            properties.load(is);
            CollectionUtils.mergePropertiesIntoMap(properties, customer);
        } catch (Exception e) {
            logger.error("Error al cargar: " + CONFIG_FILE, e);
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void setCustomer(Properties customer) {
        CollectionUtils.mergePropertiesIntoMap(customer, this.customer);
    }

    public String value(String key) {
        if (!customer.isEmpty())
            return customer.get(key);

        return null;
    }

    public Map<String, String> keys(String baseKey) {
        Map<String, String> values = null;
        values = new HashMap<>();
        for (String sk : customer.keySet()) {
            if (sk.startsWith(baseKey))
                values.put(StringUtils.substringAfter(sk, baseKey), customer.get(sk));
        }
        return values;
    }
}
