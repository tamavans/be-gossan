package es.gossan.be.config;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.BeanDefinitionStoreException;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.core.io.FileSystemResourceLoader;
import org.springframework.core.io.ResourceLoader;

import es.gossan.common.utils.Constantes;

public class GossanXmlBeanDefinitionReader extends XmlBeanDefinitionReader {

    private String path = "file:" + Constantes.App.PATH_RESOURCES;

    public GossanXmlBeanDefinitionReader(BeanDefinitionRegistry registry) {
        super(registry);
        super.setResourceLoader(new FileSystemResourceLoader());
        String pathEnviroment = System.getenv("GOSSAN_HOME");
        if (!StringUtils.isBlank(pathEnviroment)) {
            path = pathEnviroment;
        }
        Logger.getLogger(GossanXmlBeanDefinitionReader.class).info("path: " + String.valueOf(path));
    }

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
    }

    @Override
    public int loadBeanDefinitions(String location) throws BeanDefinitionStoreException {
        return super.loadBeanDefinitions(path + location);
    }

}
