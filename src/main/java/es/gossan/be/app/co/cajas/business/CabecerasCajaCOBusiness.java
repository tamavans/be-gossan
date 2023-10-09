package es.gossan.be.app.co.cajas.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cajas.mapper.CabecerasCajaCOMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("cabecerasCajaCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CabecerasCajaCOBusiness extends AdapterBasicBusiness<CabecerasCajaCODTO, CabecerasCajaCOMapper> implements ICabecerasCajaCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -9210807774499091811L;

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IArqueosCOBusiness arqueosCOBusiness;
    @Autowired
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    // private Logger logger = Logger.getLogger(CabecerasCajaCOBusiness.class);

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(CabecerasCajaCOMapper cabecerasCajaCODAO) {
        super.setDao(cabecerasCajaCODAO);
    }

    @Override
    protected void beforeCreate(CabecerasCajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCaja() == null || dto.getCaja().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_CAJA_OBL));
        }
        if (dto.getImpInicial() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_IMPINI_OBL));
        }
        dto.setFecApertura(new Date());
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cerrarCaja(CabecerasCajaCODTO dto) throws BusinessException, RuleException, ApiException {
        GosUserDTO user = null;

        if (dto == null || dto.getImpTotal() == null || dto.getImpTotal().doubleValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_IMP_TOTAL));
        }

        if (dto.getArqueos() == null || dto.getArqueos().isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_RECUENTO));
        }

        for (ArqueosCODTO item : dto.getArqueos()) {
            if (item.getNumCantidad() != null && item.getNumCantidad().intValue() < 0) {
                // Se ha relizado un arqueo negativo en la moneda x, revise el recuento.
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_VNEGATIVO, item.getMoneda().getName()));
            }
        }

        boolean encontrado = false;

        if (dto.getImpSobrante() != null || dto.getImpFaltante() != null) {
            for (ArqueosCODTO item : dto.getArqueos()) {
                if (item.getNumCantidad() != null && item.getNumCantidad().intValue() > 0) {
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_ARQUEO_VACIO));
                // No se ha informado ninguna cantidad en el arqueo revise el recuento.
            }
        }

        user = contextApp.getUser();
        if (user != null && !StringUtils.isBlank(user.getUsername())) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            dto.setTxtUsuario("Usuario Desconocido");
        }
        dto.setFecCierre(new Date());

        try {
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        for (ArqueosCODTO item : dto.getArqueos()) {
            if (item.getNumCantidad() != null && item.getNumCantidad().intValue() > 0) {
                item.setCabecera(dto);
                arqueosCOBusiness.create(item);
            }
        }

        CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
        cabecera.setCaja(dto.getCaja());
        cabecera.setImpInicial(dto.getImpTotal());
        create(cabecera);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CabecerasCajaCODTO> obtenerCabecerasVacias(CabecerasCajaCODTO dto) throws BusinessException {
        if (dto == null || dto.getCaja() == null || dto.getCaja().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerCabecerasVacias(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean estaCabCajaCerrada(CabecerasCajaCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Fata id");
        }
        try {
            Long result = getDao().estaCabCajaCerrada(dto);
            return result != null && result.longValue() >= 1;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    @Override
    public CabecerasCajaCODTO findCabeceraActiva() throws BusinessException, RuleException, ApiException {
        CabecerasCajaCODTO cabeceraCaja = null;

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
            filtro.setTxtUsuario(user.getUsername());

            List<CajasUsuariosCODTO> cajasUsuariosList = cajasUsuariosCOBusiness.find(filtro);

            if (cajasUsuariosList != null && !cajasUsuariosList.isEmpty()) {
                CabecerasCajaCODTO cabeceraCajaFind = new CabecerasCajaCODTO();
                cabeceraCajaFind.setCaja(new CajasCODTO(cajasUsuariosList.get(0).getCodCaja()));
                cabeceraCajaFind.setActiva(true);

                List<CabecerasCajaCODTO> cabecerasCajaList = find(cabeceraCajaFind);

                if (cabecerasCajaList != null && !cabecerasCajaList.isEmpty()) {
                    cabeceraCaja = cabecerasCajaList.get(0);
                }
            }
        }

        return cabeceraCaja;
    }
}