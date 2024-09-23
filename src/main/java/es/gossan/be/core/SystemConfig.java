package es.gossan.be.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import es.gossan.common.utils.Constantes;

public class SystemConfig {

    private static final String CONFIG_FILE = "be_app.properties";
    private static final Logger logger = LoggerFactory.getLogger(SystemConfig.class);

    private final Map<String, String> customer = new HashMap<>();

    public SystemConfig() {
        // Cargamos las propiedades definidas en el war
        try (InputStream is = this.getClass().getResourceAsStream(CONFIG_FILE)) {
            Properties properties = new Properties();
            properties.load(is);
            CollectionUtils.mergePropertiesIntoMap(properties, customer);
        } catch (Exception e) {
            logger.error(String.format("Error al cargar: %s", CONFIG_FILE), e);
        }

        // Cargamos las propiedades definidas en el fichero de configuración específico del cliente
        if (new File(Constantes.App.PATH_CONFIG + CONFIG_FILE).exists()) {
            try (InputStream is = new FileInputStream(Constantes.App.PATH_CONFIG + CONFIG_FILE)) {
                Properties properties = new Properties();
                properties.load(is);
                CollectionUtils.mergePropertiesIntoMap(properties, customer);
            } catch (Exception e) {
                logger.error(String.format("Error al cargar: %s", Constantes.App.PATH_CONFIG + CONFIG_FILE), e);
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
