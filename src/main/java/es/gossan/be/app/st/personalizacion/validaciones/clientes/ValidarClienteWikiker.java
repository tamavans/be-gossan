package es.gossan.be.app.st.personalizacion.validaciones.clientes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.app.ra.process.controller.EnvioAlarmasRADE;
import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.app.ra.alarmas.TiposAlarmasEnum;
import es.gossan.common.utils.Constantes;

@Component("validarClienteWikiker")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteWikiker extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    private static Logger logger = Logger.getLogger(ValidarClienteWikiker.class);

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        super.validar(cliente);

        boolean esClientePotencial = false;
        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO at : cliente.getAtributos()) {
                if (at.getAtributo() != null && at.getAtributo().getId() != null
                        && at.getAtributo().getId().longValue() == Constantes.Atributos.CLIENTE_POTENCIAL
                        && ("SI".equalsIgnoreCase(at.getName()) || "SÍ".equalsIgnoreCase(at.getName()) || "YES".equalsIgnoreCase(at.getName()))) {
                    esClientePotencial = true;
                    break;
                }
            }
        }

        if (!esClientePotencial) {
            ParamGSDTO param = getParamGSBusiness().obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_SUBJECT);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                if (!StringUtils.isBlank(cliente.getTxtEmail()) && !StringUtils.isBlank(cliente.getTxtUsuarioWeb())
                        && !StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                    boolean generarAlarma = false;

                    try {
                        Integer count = super.getDao().existe(cliente);
                        generarAlarma = count == null || count.intValue() == 0;
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }

                    if (generarAlarma) {

                        AlarmasRADTO a = new AlarmasRADTO();
                        a.setTxtDirmail(EnvioAlarmasRADE.PREFIJO_MAILTO + cliente.getTxtEmail());

                        String locale = "";

                        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
                            for (ClienteAtributoCCDTO atr : cliente.getAtributos()) {
                                if (atr.getAtributo().getId() == Constantes.Atributos.LOCALE_CLIENTE) {
                                    locale = "_" + StringUtils.trim(atr.getName());
                                }
                            }
                        }

                        a.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);
                        a.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());

                        a.setTxtSubject(param.getValor());
                        param = getParamGSBusiness().obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_TEMPLATE.getKey() + locale);
                        try {
                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                ObjectMapper omapper = new ObjectMapper();
                                Map<String, String> map = new HashMap<>();
                                map.put(Constantes.Mail.Config.TEMPLATE, param.getValor());
                                map.put(Constantes.Mail.Body.Clientes.Wikiker.AlertaAreaCliente.USER, cliente.getTxtUsuarioWeb());
                                map.put(Constantes.Mail.Body.Clientes.Wikiker.AlertaAreaCliente.PASSWD, cliente.getTxtPasswordWeb());
                                map.put(Constantes.Mail.Body.Clientes.Wikiker.AlertaAreaCliente.NOMBRE_CLIENTE, cliente.getTxtNombre());

                                a.setTxtTexto(omapper.writeValueAsString(map));
                                if (cliente.getAlarmas() == null)
                                    cliente.setAlarmas(new ArrayList<>());
                                cliente.getAlarmas().add(a);
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }
        }
    }

}
