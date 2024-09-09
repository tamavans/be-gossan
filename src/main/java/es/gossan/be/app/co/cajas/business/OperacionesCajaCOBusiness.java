package es.gossan.be.app.co.cajas.business;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cajas.mapper.OperacionesCajaCOMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.kernel.app.co.cajas.business.ICabecerasCajaCOBusiness;
import es.gossan.kernel.app.co.cajas.business.IConceptosCajaCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.OperacionesCajaCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;

@Component("operacionesCajaCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class OperacionesCajaCOBusiness extends AdapterBasicBusiness<OperacionesCajaCODTO, OperacionesCajaCOMapper>
        implements IOperacionesCajaCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 6107167487812154183L;

    private Logger logger = Logger.getLogger(OperacionesCajaCOBusiness.class);

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IConceptosCajaCOBusiness conceptosCajaCOBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    @Autowired
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(OperacionesCajaCOMapper operacionesCajaCODAO) {
        super.setDao(operacionesCajaCODAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(OperacionesCajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getConcepto() == null || (dto.getConcepto().getId() == null && StringUtils.isBlank(dto.getConcepto().getName()))) {
            // El concepto es obligatorio
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_CONCEPTOS));
        }

        if (dto.getCabecera() == null || dto.getCabecera().getId() == null) {
            // Es obligatorio indicar la caja
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_CABECERA));
        }

        if (dto.getIndOperacion() == null) {
            // Es obligatorio indicar el tipo de operacion (cargo o abono)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_TIPO_OPERACION));
        }

        if (dto.getImpOperacion() == null) {
            // Es obligatorio indicar el importe de la operacion
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_IMPORTE));
        }

        if (dto.getImpOperacion().doubleValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_IMPORTE_POSTIVO));
        }

        if (dto.getImpOperacion().doubleValue() > 9999999999d) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_IMPORTE_MAXIMO));
        }
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            dto.setTxtUsuario("Desconocido");
            logger.warn(this.getClass().toString() + " >>> beforeCreate: - Usuario desconocido -");
        }

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAJA_MODO_CIERRE);
        if (param != null && !StringUtils.isBlank(param.getValor()) && param.getValor().trim().equals("1")) {
            CabecerasCajaCODTO cabecera = null;
            cabecera = cabecerasCajaCOBusiness.findById(dto.getCabecera());
            if (cabecera.getFecCierre() == null
                    && UtilsEnum.instance.limpiarFecha(cabecera.getFecApertura()).before(UtilsEnum.instance.limpiarFecha(new Date()))) {
                SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VALIDACION_CIERRE_DIARIO,
                        sdf.format(cabecera.getFecApertura())));
            }
        }

        dto.setFecOperacion(new Date());

        if (dto.getConcepto().getId() == null) {
            conceptosCajaCOBusiness.create(dto.getConcepto());
        }
    }

    @Override
    public double calcularTotalEnCaja(OperacionesCajaCODTO dto) throws BusinessException {
        double total = 0.0;
        List<OperacionesCajaCODTO> list;
        IntroCarteraCODTO filtroIntro = null;
        List<IntroCarteraCODTO> ilist = null;

        if (dto == null || dto.getCabecera() == null || dto.getCabecera().getId() == null || dto.getCabecera().getCaja() == null
                || dto.getCabecera().getCaja().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta parametros");
        }

        try {
            CabecerasCajaCODTO cabecera = cabecerasCajaCOBusiness.findById(dto.getCabecera());
            if (cabecera.getImpInicial() != null) {
                total = cabecera.getImpInicial().doubleValue();
            }
            cabecera = null;
            list = super.doFind(dto);
            if (list != null && !list.isEmpty()) {
                for (OperacionesCajaCODTO item : list) {
                    if (item.getImpOperacion() != null && item.getImpOperacion().doubleValue() > 0) {
                        if (item.getIndOperacion() != null && item.getIndOperacion().intValue() == 1) {
                            total += item.getImpOperacion().doubleValue();
                        } else {
                            total -= item.getImpOperacion().doubleValue();
                        }
                    }
                }
            }
            list = null;

            filtroIntro = new IntroCarteraCODTO();
            filtroIntro.setCodCabeceraCaja(dto.getCabecera().getId());
            ilist = introCarteraCOBusiness.find(filtroIntro);
            if (ilist != null && !ilist.isEmpty()) {
                for (IntroCarteraCODTO item : ilist) {
                    total += ((item.getImpHaber() != null) ? item.getImpHaber().doubleValue() : 0d)
                            - (item.getImpDebe() != null ? item.getImpDebe().doubleValue() : 0d);
                }
            }
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return total;
    }
}