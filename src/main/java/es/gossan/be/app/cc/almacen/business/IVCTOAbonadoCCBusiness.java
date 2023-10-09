package es.gossan.be.app.cc.almacen.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVCTOAbonadoCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosPuertosCTOEnum;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.formatters.DireccionFormatter;

@Component("ivCTOAbonadoCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCTOAbonadoCCBusiness extends AdapterBasicBusiness<IVCTOAbonadoCCDTO, IVCTOAbonadoCCMapper> implements IIVCTOAbonadoCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -1255918795774185258L;

    @Override
    @Autowired(required = true)
    public void setDao(IVCTOAbonadoCCMapper ivCTOAbonadoCCDAO) {
        super.setDao(ivCTOAbonadoCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(IVCTOAbonadoCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCto() == null || dto.getCto().getId() == null || dto.getPuerto() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeCreate(IVCTOAbonadoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarCTOAbonado(dto);
        dto.setFecIntro(new Date());
    }

    @Override
    protected void beforeModify(IVCTOAbonadoCCDTO dto) throws RuleException, BusinessException {

    }

    @Override
    protected IVCTOAbonadoCCDTO doModify(IVCTOAbonadoCCDTO dto) throws BusinessInternalException {
        synchronized (IVCTOAbonadoCCBusiness.class) {
            if (dto.getAbonado() != null && dto.getAbonado().getId() != null) {
                IVCTOAbonadoCCDTO old = new IVCTOAbonadoCCDTO(dto.getCto());
                old.setPuerto(dto.getPuerto());
                old = findById(old);
                if (old.getAbonado() != null && old.getAbonado().getId() != null && !old.getAbonado().getId().equals(dto.getAbonado().getId())) {
                    // "Puerto ocupado por otro abonado"
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_ABONADO_ASIGNADO));
                }
            }
            dto.setFecIntro(new Date());
            super.doModify(dto);
        }
        return dto;
    }

    private void validarCTOAbonado(IVCTOAbonadoCCDTO dto) throws RuleException {
        dto.setFecIntro(new Date());
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null)
            dto.setEstado(0);

        if (dto.getAbonado() != null && dto.getAbonado().getId() != null && (dto.getEstado() == null || dto.getEstado().intValue() == 0))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_ABONADO_REQ_ESTADO));

        if (dto.getEstado() == null) {
            dto.setEstado(0);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void baja(IVCTOAbonadoCCDTO dto) throws BusinessException, ApiException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        try {
            List<IVCTOAbonadoCCDTO> listaBaja = find(new IVCTOAbonadoCCDTO().add(dto.getAbonado()));
            if (listaBaja != null && !listaBaja.isEmpty()) {
                String observaciones = "";
                if (dto.getAbonado().getCliente() != null && dto.getAbonado().getCliente().getId() != null) {
                    observaciones = String.valueOf(dto.getAbonado().getCliente().getId()) + " - ";
                }

                if (!StringUtils.isBlank(dto.getAbonado().getTxtTerminal())) {
                    observaciones += dto.getAbonado().getTxtTerminal() + " - ";
                }
                if (dto.getAbonado().getDireccion() != null && dto.getAbonado().getDireccion().getId() != null) {
                    observaciones += DireccionFormatter.generarDireccion(dto.getAbonado().getDireccion(),
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE));
                }
                for (IVCTOAbonadoCCDTO item : listaBaja) {
                    item.setAbonado(new AbonadosCCDTO());
                    item.setFecIntro(new Date());
                    item.setDescription(observaciones);
                    item.setEstado(EstadosPuertosCTOEnum.BAJA.valor());
                    modify(item);
                }
            }
        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void saveAll(List<IVCTOAbonadoCCDTO> list) throws RuleException, BusinessException, ApiException {
        if (list != null) {
            for (IVCTOAbonadoCCDTO item : list) {
                required2Save(item);
                this.modify(item);
            }
        }
    }

    private void required2Save(IVCTOAbonadoCCDTO item) throws BusinessException, RuleException, ApiException {
        IVCTOAbonadoCCDTO old = null;
        if (item.getCto() == null || item.getCto().getId() == null || item.getEstado() == null
                || EstadosPuertosCTOEnum.inverse(item.getEstado().intValue()) == null || item.getPuerto() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        if (item.getEstado().intValue() == EstadosPuertosCTOEnum.OCUPADO.valor()
                && (item.getAbonado() == null || item.getAbonado().getId() == null)) {
            // "No se puede marcar un puerto como bloqueado"
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_ABONADO_PUERTO_BLOQUEADO, String.valueOf(item.getPuerto())));
        }
        old = findById(item);
        if (old.getEstado().intValue() == EstadosPuertosCTOEnum.OCUPADO.valor()
                && item.getEstado().intValue() != EstadosPuertosCTOEnum.OCUPADO.valor()) {
            // throw new RuleException("No se puede modificar un puerto bloqueado");
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_ABONADO_PUERTO_BLOQUEADO_MODIF, String.valueOf(item.getPuerto())));
        }
    }

}