package es.gossan.be.app.cc.clientes.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.be.app.cc.clientes.mapper.GestionDocumentalCCMapper;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.NotFoundRequestException;
import es.gossan.be.system.communication.mail.business.ClienteMailBusiness;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.EstadosDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalMailDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.ProcesoImpresionConfig;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;

@Component("gestionDocumentalCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GestionDocumentalCCBusiness extends AdapterBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper>
        implements IGestionDocumentalCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1991198278135954896L;
    private static final Logger logger = Logger.getLogger(GestionDocumentalCCBusiness.class);

    @Autowired
    private ILogCCBusiness logCCBusiness;
    @Autowired
    private ICATClienteBusiness catClienteBusiness;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness;

    @Autowired
    private IGestionDocumentalFactory gestionDocumentalFactory;

    private IGestionDocumentalStrategy strategy = null;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(GestionDocumentalCCMapper gestionDocumentalCCDAO) {
        super.setDao(gestionDocumentalCCDAO);
    }

    @PostConstruct
    @Override
    public void init() {
        try {
            strategy = gestionDocumentalFactory.getStrategy();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected void beforeCreate(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
        if (dto.getIndEstado() == null) {
            dto.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValor());
        }
    }

    @Override
    protected void afterCreate(GestionDocumentalCCDTO dto, GestionDocumentalCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        if (dto.getBinFichero() != null) {
            strategy.persistFile(dto);
        }
    }

    @Override
    protected void afterModify(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        if (dto.getBinFichero() != null) {
            if (strategy.exists(dto)) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_ERROR_MODIFICAR_FICHERO));
            } else {
                strategy.persistFile(dto);
            }
        }

    }

    @Override
    protected void afterDelete(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        strategy.deleteFile(dto);

        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + String.valueOf(dto.getCodCliente()) + "] ");
        log.setTxtOperacion(LogCCBusiness.OPERACION.BORRAR_DOCUMENTO.name());
        log.setClass(GestionDocumentalCCBusiness.class);
        logCCBusiness.create(log);
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getIndEstado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            getDao().modificarEstado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        try {
            LogCCDTO log = new LogCCDTO();
            log.setCodAbonado(null);
            log.setCodCliente(String.valueOf(dto.getId()));
            log.setDescription("Documento [ id:" + String.valueOf(dto.getId()) + " ; estado: " + String.valueOf(dto.getIndEstado()) + " ] ");
            log.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR_ESTADO_DOCUMENTO.name());
            log.setClass(GestionDocumentalCCBusiness.class);
            logCCBusiness.create(log);
        } catch (RuleException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void beforeModify(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            return getDao().obtenerComboTipos(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambioCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    private void validar(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        // if (dto.getBinFichero() == null) {
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_VAL_DOCUMENTO));
        // }

        if (dto.getCodCliente() == null && dto.getCodCliente().longValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta el código de cliente.");
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_VAL_NOMBRE));
        }

        dto.setFecFichero(new Date());
    }

    /**
     * TODO: Pensar en otro modo... No me gusta la logica en los getter puede ser peligroso
     * 
     * @return the file
     */
    @Override
    public StreamDTO getFile(GestionDocumentalCCDTO dto) {
        return this.getFile(dto, "");
    }

    /**
     * TODO: Pensar en otro modo... No me gusta la logica en los getter puede ser peligroso
     * 
     * @return the file
     */
    @Override
    public StreamDTO getFile(GestionDocumentalCCDTO dto, String contentType) {

        if (dto != null)
            if (dto.getBinFichero() != null && dto.getBinFichero().length > 0) {

                return new StreamDTO(dto.getBinFichero(), dto.getName());
            } else {
                if (dto.getId() != null) {
                    try {
                        if (StringUtils.isBlank(dto.getName()))
                            dto = findById(dto);
                        dto.setBinFichero(strategy.readFile(dto));
                        return new StreamDTO(dto.getBinFichero(), contentType, dto.getName());
                        // return StreamDTO.builder().stream(dto.getBinFichero()).contentType().name(dto.getName()).build();
                    } catch (Throwable e) {
                        BusinessException be = new BusinessException(UtilsEnum.instance.toStringObject(dto), e);
                        Logger.getLogger(GestionDocumentalCCDTO.class).error(be.getMessage(), be);
                        be = null;
                        dto.setBinFichero(null);
                    }
                }
            }
        return null;
    }

    public void sendFile(GestionDocumentalMailDTO mailRequest) throws RuleException {
        StreamDTO stream = null;

        if (StringUtils.isBlank(mailRequest.getSubject()) || StringUtils.isBlank(mailRequest.getBody()) || StringUtils.isBlank(mailRequest.getMail())
                || mailRequest.getDoc() == null || mailRequest.getDoc().getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));

        try {
            stream = getFile(new GestionDocumentalCCDTO(mailRequest.getDoc().getId()));
            if (stream != null && stream.getStream() != null) {

                Map<String, String> param = new HashMap<String, String>();
                param.put("body", mailRequest.getBody());

                MailDTO mdto = new MailDTO();
                ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    mdto.setTemplate(p.getValor());
                } else {
                    mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_GESTOR_DOCUMENTAL);
                }
                mdto.setSubject(mailRequest.getSubject());

                CATClienteDTO catcli = null;
                if (mailRequest.getCodCliente() != null) {
                    catcli = catClienteBusiness.obtenerCatCliente(new CATClienteDTO().setCodClienteObject(mailRequest.getCodCliente()));
                }
                if (catcli != null && !StringUtils.isBlank(catcli.getTxtFichero())) {

                    Properties javaMailProperties = null;
                    Map<String, String> mapConfig = new HashMap<String, String>();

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
                        logger.error(e.getMessage(), e);
                    }
                    clienteMailBusiness.inicializarJavaMail(mapConfig, javaMailProperties);
                }
                String[] listMail = StringUtils.split(StringUtils.replace(mailRequest.getMail(), ",", ";"), ";");
                if (listMail != null && listMail.length > 0) {
                    mdto.setMails(new ArrayList<>());
                    for (String sm : listMail) {
                        if (EmailValidator.instance.validarMail(sm)) {
                            mdto.getMails().add(sm);
                        }
                    }
                }
                AttachementDTO adjunto = new AttachementDTO();
                if (!StringUtils.isBlank(mailRequest.getDoc().getName())) {
                    adjunto.setName(mailRequest.getDoc().getName());
                } else {
                    adjunto.setName(stream.getName());
                }
                adjunto.setData(stream.getStream());
                try {
                    clienteMailBusiness.sendMail(mdto, param, adjunto);
                } catch (MailGosException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            } else {
                throw new NotFoundRequestException();
            }

        } catch (BusinessException re) {
            logger.error(re.getMessage(), re);
            throw new InternalErrorException();
        }
    }

    @Override
    public List<GestionDocumentalCCDTO> obtenerDocumentosMigracion(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerDocumentosMigracion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}