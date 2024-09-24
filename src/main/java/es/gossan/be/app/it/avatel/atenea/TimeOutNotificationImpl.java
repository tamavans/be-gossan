package es.gossan.be.app.it.avatel.atenea;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.it.atenea.ITimeOutNotification;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("timeOutNotificationImpl")
@Scope("prototype")
public class TimeOutNotificationImpl implements ITimeOutNotification {

    private static final Logger logger = LoggerFactory.getLogger(TimeOutNotificationImpl.class);
    @Autowired
    private IMailBusiness mailBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    public void init() {
    }

    @Override
    public void enviarNotificacion(CreateSubscriberLine line, String ateneaUsername) {

        ParamGSDTO paramMail = null;
        ParamGSDTO paramSubject = null;
        try {
            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_TIMEOUT_ATENEA_MAIL);
            paramSubject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_TIMEOUT_ATENEA_SUBJECT);
        } catch (BusinessException e) {
            logger.error("error", e);
        }

        MailDTO mailConfig = new MailDTO();
        mailConfig.setSubject(paramSubject.getValor());
        mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(paramMail.getValor())));
        mailConfig.setTemplate(MailBusiness.TEMPLATE_DISK_NOTIFICACION_GENERICO);

        Map<String, Object> data = new HashMap<>();
        Map<String, String> values = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME);
        data.put("title",
                "Timeout ATENEA : Se ha recibido un timeout por parte de ATENEA a las " + sdf.format(new Date()) + " en la siguiente solicitud");
        data.put("values", values);
        values.put("Usuario ATENEA que realiza la petición: ", ateneaUsername);
        values.put("MSISDN padre: ", "-");
        values.put("Línea Adicional", "NO");

        if (line instanceof CreateAdditionalLine) {
            values.put("Línea Adicional", "SI");
            values.put("Id Cliente: ", ((CreateAdditionalLine) line).getCustomer().getCustomerId());
            values.put("MSISDN padre: ", ((CreateAdditionalLine) line).getParentMsisdn());
        } else {
            values.put("Id Cliente: ", ((CreateLine) line).getCustomer().getCustomerId());
        }

        values.put("MSISDN Afectado: ", line.getSubscribers().getMsisdn());
        values.put("offerId de la tarifa ATENEA que ha contratado: ", Long.toString(line.getSubscribers().getOfferId()));

        mailConfig.setParamsTemplate(data);

        try {
            mailBusiness.config();
            mailBusiness.sendMailAsync(mailConfig);
        } catch (MailGosException | BusinessException e) {
            logger.error(e.getMessage(), e);
        }

    }

    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
