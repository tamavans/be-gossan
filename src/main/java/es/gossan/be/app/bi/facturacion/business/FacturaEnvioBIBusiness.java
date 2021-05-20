package es.gossan.be.app.bi.facturacion.business;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.communication.mail.business.IEnvioFacturasMailBusiness;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaEnvioDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.ProcesoImpresionConfig;

@Component("facturaEnvioBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaEnvioBIBusiness implements IFacturaEnvioBIBusiness {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ProcesoEnvioFacturacion procesoEnvioFacturacion;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private ICATClienteBusiness catClienteBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @Override
    public void envioFacturaDesdeFichero(FacturaEnvioDTO data) throws BusinessException, RuleException {

        List<FacturaBIDTO> list = null;

        PIConfigDTO xmlMailConfig = null;
        try {
            xmlMailConfig = ProcesoImpresionConfig.parser.obtenerDatos(data.getConfigFile());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (xmlMailConfig != null) {
            if (data.getFormaPago() == null) {
                list = getFacturas("", data);
            } else {
                list = getFacturasPorFormaPago("", data);
            }

            Properties javaMailProperties = null;
            Map<String, String> mapConfig = new HashMap<>();
            if (xmlMailConfig.getControl() != null && !xmlMailConfig.getControl().isEmpty()) {
                for (FieldItemDTO i : xmlMailConfig.getControl()) {
                    if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {
                        if (javaMailProperties == null) {
                            javaMailProperties = new Properties();
                        }
                        javaMailProperties.put(StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                                i.getValue());
                    } else {
                        mapConfig.put(i.getName(), i.getValue());
                    }
                }
            }

            if (!mapConfig.containsKey("origenPeticion")) {
                mapConfig.put("origenPeticion", Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA_MASIVO.getValor()));
            }

            procesoEnvioFacturacion.enviar(mapConfig, javaMailProperties, data.getMailNotification(), data.getNombreFactura(), list);
        }
    }

    @Override
    public void enviarFactura(FacturaBIDTO dto, String mailNotificacion) throws BusinessException, RuleException {
        if (dto == null || dto.getId() == null || StringUtils.isBlank(dto.getMail()) || dto.getCodCliente() == null || dto.getFecEmision() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        CATClienteDTO catcli = new CATClienteDTO();
        catcli.setCodCliente(dto.getCodCliente());
        catcli = catClienteBusiness.obtenerCatCliente(catcli);

        Map<String, String> mapConfig = new HashMap<>();
        Properties javaMailProperties = null;

        if (!StringUtils.isBlank(catcli.getTxtFichero())) {
            PIConfigDTO pic;
            try {
                pic = ProcesoImpresionConfig.parser.obtenerDatos(catcli.getTxtFichero());
                if (pic.getControl() != null && !pic.getControl().isEmpty()) {
                    for (FieldItemDTO i : pic.getControl()) {
                        if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {
                            if (javaMailProperties == null) {
                                javaMailProperties = new Properties();
                            }
                            javaMailProperties.put(
                                    StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                                    i.getValue());
                        } else {
                            mapConfig.put(i.getName(), i.getValue());
                        }
                    }
                }
            } catch (Exception e) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_BUSCADOR_FACTURAS_ERROR_ENVIO));
            }
        } else {
            ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                mapConfig.put("host", paramMail.getValor());
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PORT);
            if (paramMail != null) {
                mapConfig.put("port", paramMail.getValor());
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_USR);
            if (paramMail != null) {
                mapConfig.put("user", paramMail.getValor());
            } else {
                mapConfig.put("user", null);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PASS);
            if (paramMail != null) {
                mapConfig.put("pass", paramMail.getValor());
            } else {
                mapConfig.put("pass", null);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PROTOCOLO);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                mapConfig.put("protocol", paramMail.getValor());
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
            if (paramMail != null) {
                mapConfig.put("from", paramMail.getValor());
            } else {
                mapConfig.put("from", null);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_NAME);
            if (paramMail != null) {
                mapConfig.put("fromName", paramMail.getValor());
            } else {
                mapConfig.put("fromName", null);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_REPLY);
            if (paramMail != null) {
                mapConfig.put("reply", paramMail.getValor());
            } else {
                mapConfig.put("reply", mapConfig.get("from"));
            }

            int i = 0;
            String key = null;

            do {
                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_KEY_PROPERTIES.getKey() + String.valueOf(i));

                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    if (javaMailProperties == null) {
                        javaMailProperties = new Properties();
                    }
                    key = paramMail.getValor();

                    paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_VALUE_PROPERTIES.getKey() + String.valueOf(i));
                    if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                        javaMailProperties.put(key, paramMail.getValor()); //
                    }
                }
                i++;
            } while (paramMail != null);
            key = null;

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_INDIVIDUAL_FACTURA);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                mapConfig.put("template", paramMail.getValor());
            } else {
                mapConfig.put("template", IEnvioFacturasMailBusiness.TEMPLATE_MAIL_ENVIO_FACTURA);
            }

            paramMail = null;
        }

        if (!mapConfig.containsKey("origenPeticion")) {
            mapConfig.put("origenPeticion", Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA.getValor()));
        }

        procesoEnvioFacturacion.enviar(mapConfig, javaMailProperties, mailNotificacion, dto.getNumFactura(), Arrays.asList(dto));
    }

    private List<FacturaBIDTO> getFacturasPorFormaPago(String query, FacturaEnvioDTO data) {
        return jdbcTemplate.query(query, new Object[] { data.getPeriodo(), data.getTipoImpresion(), data.getFormaPago() }, getMapper());
    }

    private List<FacturaBIDTO> getFacturas(String query, FacturaEnvioDTO data) {
        return jdbcTemplate.query(query, new Object[] { data.getPeriodo(), data.getTipoImpresion() }, getMapper());
    }

    private RowMapper<FacturaBIDTO> getMapper() {
        return (rs, rowNum) -> {
            FacturaBIDTO f = new FacturaBIDTO();
            f.setFecEmision(rs.getDate("fec_emision"));
            f.setId(rs.getLong("NUM_FACTINTERNO"));
            f.setMail(rs.getString("TXT_EMAIL"));

            try {
                f.setCodCliente(rs.getLong("COD_CLIENTE"));
            } catch (Exception e) {
                f.setCodCliente(null);
            }

            try {
                f.setNumFactura(rs.getString("NUM_FACTURA"));
            } catch (Exception e) {
                f.setNumFactura(null);
            }

            return f;
        };
    }
}
