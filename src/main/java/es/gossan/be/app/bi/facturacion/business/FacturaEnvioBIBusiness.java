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
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.be.system.communication.mail.business.ConfigMailDTO;
import es.gossan.be.system.communication.mail.business.IConfigMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaEnvioDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.ProcesoImpresionConfig;

@Component("facturaEnvioBIBusiness")
@RequestScope
public class FacturaEnvioBIBusiness implements IFacturaEnvioBIBusiness {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ProcesoEnvioFacturacion procesoEnvioFacturacion;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private IConfigMailBusiness configMailBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

    @Override
    public void envioFacturaDesdeFichero(FacturaEnvioDTO data, GosUserDTO gosUserDTO) throws BusinessException, RuleException, ApiException {

        List<FacturaBIDTO> list = null;

        PIConfigDTO xmlMailConfig = null;
        try {
            xmlMailConfig = ProcesoImpresionConfig.parser.obtenerDatos(data.getConfigFile());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (xmlMailConfig != null) {
            if (data.getFormaPago() == null) {
                list = getFacturas(xmlMailConfig.getQuery(), data);
            } else {
                list = getFacturasPorFormaPago(xmlMailConfig.getQuery(), data);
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

            if (!mapConfig.containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
                mapConfig.put(Constantes.Mail.Config.Facturas.ORIGEN_PETICION, Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA_MASIVO.getValor()));
            }

            procesoEnvioFacturacion.enviar(mapConfig, javaMailProperties, data.getMailNotification(), data.getNombreFactura(), list, true,
                    gosUserDTO);
        }
    }

    @Override
    public void enviarFactura(FacturaBIDTO dto, String mailNotificacion, GosUserDTO gosUserDTO)
            throws BusinessException, RuleException, ApiException {
        if (dto == null || dto.getId() == null || StringUtils.isBlank(dto.getMail()) || dto.getCodCliente() == null || dto.getFecEmision() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }

        ConfigMailDTO configMail = configMailBusiness.ofCliente(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodCliente())));

        if (configMail == null) {
            configMail = configMailBusiness.ofGsParam();
        }

        if (configMail != null) {
            if (!configMail.getConfig().containsKey(Constantes.Mail.Config.TEMPLATE)) {
                ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_INDIVIDUAL_FACTURA);
                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    configMail.getConfig().put(Constantes.Mail.Config.TEMPLATE, paramMail.getValor());
                }
            }

            if (!configMail.getConfig().containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
                configMail.getConfig().put(Constantes.Mail.Config.Facturas.ORIGEN_PETICION,
                        Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA.getValor()));
            }

            procesoEnvioFacturacion.enviar(configMail.getConfig(), configMail.getProperties(), mailNotificacion, dto.getNumFactura(),
                    Arrays.asList(dto), false, gosUserDTO);
        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_MAIL_NOT_CONFIG, dto.getMail()));
        }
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
