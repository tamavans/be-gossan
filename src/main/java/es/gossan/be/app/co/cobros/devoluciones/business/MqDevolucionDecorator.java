package es.gossan.be.app.co.cobros.devoluciones.business;

import java.io.IOException;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.messages.MessageDevolucionDTO;

@Component("mqDevolucionDecorator")
@Scope("prototype")
public class MqDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = LoggerFactory.getLogger(MqDevolucionDecorator.class);

    @Autowired
    private IMessageMQBusiness messageMQBusiness;
    @Autowired
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_MQ_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            MessageDevolucionDTO messageDevolucion = new MessageDevolucionDTO();
            messageDevolucion.setDevolucion(dto);

            messageMQBusiness
                    .create(new MessageMQDTO(objectMapper.writeValueAsString(messageDevolucion), new QueueMQDTO(ConstantesMQ.Queues.DEVOLUCION)));
        } catch (IOException ex) {
            logger.error(ex.getMessage(), ex);
        }

        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        // No existen parámetros a caggar
    }
}
