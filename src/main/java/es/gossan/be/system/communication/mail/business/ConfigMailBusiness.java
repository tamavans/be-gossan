package es.gossan.be.system.communication.mail.business;

import java.util.HashMap;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.be.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.be.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.utils.ProcesoImpresionConfig;

@Component("configMailBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ConfigMailBusiness implements IConfigMailBusiness {

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private ICATClienteBusiness catClienteBusiness;
    @Autowired
    private INumSerieBIBusiness numSerieBIBusiness;
    @Autowired
    private IEmpresaBIBusiness empresaBIBusiness;

    private static final String REPLY = "reply";
    private static final String FROM_NAME = "fromName";
    private static final String FROM = "from";
    private static final String PROTOCOL = "protocol";
    private static final String PASS = "pass";
    private static final String USER = "user";
    private static final String PORT = "port";
    private static final String HOST = "host";

    public ConfigMailDTO ofGsParam() throws BusinessException {

        ConfigMailDTO configMail = new ConfigMailDTO();

        configMail.setConfig(new HashMap<>());

        ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(HOST, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PORT);
        if (paramMail != null) {
            configMail.getConfig().put(PORT, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_USR);
        if (paramMail != null) {
            configMail.getConfig().put(USER, paramMail.getValor());
        } else {
            configMail.getConfig().put(USER, null);
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PASS);
        if (paramMail != null) {
            configMail.getConfig().put(PASS, paramMail.getValor());
        } else {
            configMail.getConfig().put(PASS, null);
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PROTOCOLO);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(PROTOCOL, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
        if (paramMail != null) {
            configMail.getConfig().put(FROM, paramMail.getValor());
        } else {
            configMail.getConfig().put(FROM, null);
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_NAME);
        if (paramMail != null) {
            configMail.getConfig().put(FROM_NAME, paramMail.getValor());
        } else {
            configMail.getConfig().put(FROM_NAME, null);
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_REPLY);
        if (paramMail != null) {
            configMail.getConfig().put(REPLY, paramMail.getValor());
        } else {
            configMail.getConfig().put(REPLY, configMail.getConfig().get(FROM));
        }

        int i = 0;
        String key;

        do {
            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_KEY_PROPERTIES.getKey() + String.valueOf(i));

            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {

                if (configMail.getProperties() == null) {
                    configMail.setProperties(new Properties());
                }

                key = paramMail.getValor();

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_VALUE_PROPERTIES.getKey() + String.valueOf(i));
                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    configMail.getProperties().put(key, paramMail.getValor());
                }
            }

            i++;

        } while (paramMail != null);

        if (configMail.getConfig().isEmpty() && configMail.getProperties() == null) {
            return null;
        } else {
            return configMail;
        }
    }

    @Override
    public ConfigMailDTO ofCliente(ClienteCCDTO cliente) throws BusinessException {
        String txtXmlConfigMail = null;
        ConfigMailDTO configMail = null;

        try {
            // Buscamos el fichero de configuración mail en la empresa
            if (cliente.getNumSerie() != null && cliente.getNumSerie().getId() != null) {
                cliente.setNumSerie(numSerieBIBusiness.findById(cliente.getNumSerie()));

                if (cliente.getNumSerie().getEmpresa() != null && cliente.getNumSerie().getEmpresa().getId() != null) {
                    cliente.getNumSerie().setEmpresa(empresaBIBusiness.findById(cliente.getNumSerie().getEmpresa()));

                    txtXmlConfigMail = cliente.getNumSerie().getEmpresa().getTxtXmlConfigMail();
                }
            }

            // Buscamos el fichero de configuración mail en la empresa
            if (StringUtils.isBlank(txtXmlConfigMail)) {
                txtXmlConfigMail = catClienteBusiness.obtenerCatCliente(new CATClienteDTO().setCodClienteObject(cliente.getId())).getTxtFichero();
            }

            if (!StringUtils.isBlank(txtXmlConfigMail)) {
                configMail = new ConfigMailDTO();
                configMail.setConfig(new HashMap<>());

                PIConfigDTO piConfig;
                piConfig = ProcesoImpresionConfig.parser.obtenerDatos(txtXmlConfigMail);

                if (piConfig.getControl() != null && !piConfig.getControl().isEmpty()) {

                    for (FieldItemDTO i : piConfig.getControl()) {

                        if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {

                            if (configMail.getProperties() == null) {
                                configMail.setProperties(new Properties());
                            }

                            configMail.getProperties().put(
                                    StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                                    i.getValue());
                        } else {
                            configMail.getConfig().put(i.getName(), i.getValue());
                        }
                    }
                }
            }

            return configMail;
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }
}
