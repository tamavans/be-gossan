package es.gossan.be.app.co.cajas.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cajas.ControladorCajasEnum;
import es.gossan.be.app.co.cajas.mapper.CajasCOMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("cajasCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CajasCOBusiness extends AdapterBasicBusiness<CajasCODTO, CajasCOMapper> implements ICajasCOBusiness {
    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = 2056635177097886642L;

    private static final Logger logger = Logger.getLogger(CajasCOBusiness.class);

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    @Autowired
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(CajasCOMapper cajasCODAO) {
        super.setDao(cajasCODAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CajasCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_NOMBRE_OBL));
        }
        dto.setFecCreacion(new Date());
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setTxtUsuarioAlta(user.getUsername());
        } else {
            dto.setTxtUsuarioAlta("Desconocido");
            logger.warn(this.getClass().toString() + " >>> beforeCreate: - Usuario desconocido -");
        }
    }

    @Override
    protected void afterCreate(CajasCODTO dto, CajasCODTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
        cabecera.setCaja(dto);
        cabecera.setImpInicial(0d);
        cabecerasCajaCOBusiness.create(cabecera);
        dto.setCabecera(cabecera);
    }

    @Override
    protected void beforeModify(CajasCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_NOMBRE_OBL));
        }
    }

    /*
     * Comprobamos si el la caja tiene operaciones abiertas obien ya tiene asignadas operaciones cerradas, en cualquiera de los casos expuestos
     * lanzamos un error de regla de negocio. (non-Javadoc)
     * 
     * @see es.gossan.core.business.AdapterBasicBusiness#beforeDelete(es.gossan.core.dto.BasicDTO)
     */
    @Override
    protected void beforeDelete(CajasCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        List<CajasUsuariosCODTO> clist = null;
        List<CabecerasCajaCODTO> list = null;
        // Long operaciones = null;
        CabecerasCajaCODTO filtro = null;
        CajasUsuariosCODTO filtroCaja = null;

        // // Validar operaciones en curso;
        // try {
        // // Valida si tiene operaciones asignadas la cabecera no cerrada.
        // operaciones = getDao().operacionesEnCurso(dto);
        // } catch (Exception e) {
        // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        // }
        // if (operaciones != null && operaciones.longValue() > 0) {
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_OPERACIONES));
        // }
        // operaciones = null; // liberamos la referencia

        filtro = new CabecerasCajaCODTO();
        filtro.setCaja(dto);
        // valida que las cabeceras abiertas no tengan operaciones y q no existan cabeceras cerradas.
        list = cabecerasCajaCOBusiness.obtenerCabecerasVacias(filtro);
        if (list == null || list.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_OPERACIONES));
        } else {
            for (CabecerasCajaCODTO item : list) {
                // Valida si tiene operaciones asignadas la cabecera no cerrada.
                if (item.getId() != null && item.getId().longValue() < 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_ARQUEO));
                }
                for (CabecerasCajaCODTO ele : list) {
                    cabecerasCajaCOBusiness.delete(ele);
                }
            }
        }

        filtroCaja = new CajasUsuariosCODTO();
        filtroCaja.setCodCaja(dto.getId());
        clist = cajasUsuariosCOBusiness.find(filtroCaja);
        if (clist != null && !clist.isEmpty()) {
            // Borramos todas las cajas asociadas.
            for (CajasUsuariosCODTO item : clist) {
                cajasUsuariosCOBusiness.delete(item);
            }
        }
        clist = null;

    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean operacionesEnCurso(CajasCODTO dto) throws BusinessException {
        Long value = 0l;
        if (dto != null && dto.getId() != null) {
            try {
                value = getDao().operacionesEnCurso(dto);
                return value != null && value.longValue() > 0;
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
    }

    @Override
    public CajasCODTO cajaActiva() throws BusinessException, RuleException, ApiException {
        CajasCODTO caja = null;
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
            filtro.setTxtUsuario(user.getUsername());

            List<CajasUsuariosCODTO> cajasUsuariosList = cajasUsuariosCOBusiness.find(filtro);

            if (cajasUsuariosList != null && !cajasUsuariosList.isEmpty()) {
                caja = new CajasCODTO(cajasUsuariosList.get(0).getCodCaja());
            }
        }
        return caja;
    }

    @Override
    public boolean bloquearCaja(Long codCaja) {
        return ControladorCajasEnum.instance.bloquearCaja(getKeyCajaBloqueada(codCaja));
    }

    @Override
    public void liberarCaja(Long codCaja) {
        ControladorCajasEnum.instance.liberarCaja(getKeyCajaBloqueada(codCaja));
    }

    @Override
    public boolean estaBloqueada(Long codCaja) {
        return ControladorCajasEnum.instance.estaBloqueada(getKeyCajaBloqueada(codCaja));
    }

    private String getKeyCajaBloqueada(Long codCaja) {
        final String sessionName = contextApp.getProfile().name();
        return sessionName.concat(String.valueOf(codCaja));
    }
}