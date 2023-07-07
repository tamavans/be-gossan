package es.gossan.be.app.cc.clientes.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoCliente;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.security.GosPermisosEnum;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
class ConfigureClienteCCBusinessImpl implements ConfigureClienteCCBusiness {

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private ClienteCCMapper clienteCCDAO;
    @Autowired
    private GosSecurity gosSecurity;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void setUpForNew(ClienteCCDTO dto) throws BusinessException {
        if (dto.getId() == null || dto.getModoCodigoCliente() == null || Boolean.FALSE.equals(dto.getModoCodigoCliente())) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CC_CLIENTE_SECUENCE);

            if (param == null || StringUtils.isBlank(param.getValor())) {
                try {
                    dto.setId(clienteCCDAO.nextId());
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            } else {
                try {
                    dto.setId(clienteCCDAO.secuenceId());
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }

        dto.setCodSec(1l);
        dto.setFecAlta(new Date());
        dto.setFecDesde(new Date());
        dto.setIndActuacion(0);
        dto.setIndAlta(0);

        if (dto.getIndFacturable() == null || dto.getIndFacturable().intValue() != 0) {
            dto.setIndFacturable(1);
        }

        if (dto.getCodTipcliente() == null || dto.getCodTipcliente() != TipoCliente.CON_HIJOS.getValue()) {
            dto.setCodTipcliente(TipoCliente.SIN_HIJOS.getValue());
        }

        if (dto.getDomain() == null) {
            GosUserDTO user = contextApp.getUser();
            if (user.getDominios() != null && !user.getDominios().isEmpty()) {
                dto.setDomain(user.getDominios().get(0).getId());
                for (DomainDTO d : user.getDominios()) {
                    if (d.getDf() != null && d.getDf().intValue() == 1) {
                        dto.setDomain(d.getId());
                        break;
                    }
                }
            } else {
                dto.setDomain(null);
            }
        }

        dto.setCodPassTokenSave(System.currentTimeMillis());

        if (StringUtils.isBlank(dto.getNumDiasvenc())) {
            dto.setNumDiasvenc("1");
        }

        setUpCommon(dto);
    }

    private void setUpCommon(ClienteCCDTO dto) {

        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        dto.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        dto.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        dto.setTxtIndfiscal(StringUtils.upperCase(StringUtils.trim(dto.getTxtIndfiscal())));
        dto.setTxtEmail(StringUtils.lowerCase(StringUtils.trim(dto.getTxtEmail())));

        if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null) {
            dto.setNacionalidad(new PaisGEDTO(Constantes.Direcciones.PAIS_ESP));
        }

        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }
        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                    dto.setDireccion(item.getDireccion());
                }
            }
        }
    }

    @Override
    public void setUpForUpdate(ClienteCCDTO dto, ClienteCCDTO entityOriginal) throws BusinessException {

        setUpCommon(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.VER_CCC)) {
            dto.setTxtNumformatopago(entityOriginal.getTxtNumformatopago());
            dto.setFecHastaNumFormatoPago(entityOriginal.getFecHastaNumFormatoPago());
        }

        if (dto.getCodTipcliente() == null || dto.getCodTipcliente().longValue() < 0)
            dto.setCodTipcliente(entityOriginal.getCodTipcliente());

        // Chema indica que no se permite editar el ciclo de un cliente, para modificarlo tienen que solicitarlo a soporte.
        dto.setCiclo(entityOriginal.getCiclo());
    }
}
