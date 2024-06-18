package es.gossan.be.app.mk.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaquetesMKMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("paquetesMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaquetesMKBusiness extends AdapterBasicBusiness<PaquetesMKDTO, PaquetesMKMapper> implements IPaquetesMKBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -8213567965398688242L;

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    @Autowired
    private IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness;
    @Autowired
    private IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness;
    @Autowired
    private IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness;
    @Autowired
    private IPaqueteDominioMKBusiness paqueteDominioMKBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PaquetesMKMapper paquetesMKDAO) {
        super.setDao(paquetesMKDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void afterCreate(PaquetesMKDTO dto, PaquetesMKDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (PaqueteServicioMKDTO item : dto.getServicios()) {
                item.setPaquete(created);
                paqueteServicioMKBusiness.create(item);
            }
        }

        if (dto.getImpresiones() != null) {
            PaqueteGRPImpresionMKDTO pgrp = new PaqueteGRPImpresionMKDTO().setCodPaquete(created.getId());
            for (Long grpImp : dto.getImpresiones()) {
                paqueteGRPImpresionMKBusiness.create(pgrp.setCodGRPImpresion(grpImp));
            }
        }

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            PaqueteDominioMKDTO paqueteDominioMKDTO;

            for (DomainDTO item : user.getDominios()) {
                paqueteDominioMKDTO = new PaqueteDominioMKDTO();
                paqueteDominioMKDTO.setPaquete(created);
                paqueteDominioMKDTO.setDominio(item.getId());
                paqueteDominioMKBusiness.create(paqueteDominioMKDTO);
            }
        }
    }

    @Override
    protected void beforeModify(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void afterModify(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        paqueteGRPImpresionMKBusiness.deleteByPackage(new PaqueteGRPImpresionMKDTO().setCodPaquete(dto.getId()));
        if (dto.getImpresiones() != null) {
            PaqueteGRPImpresionMKDTO pgrp = new PaqueteGRPImpresionMKDTO().setCodPaquete(dto.getId());
            for (Long grpImp : dto.getImpresiones()) {
                paqueteGRPImpresionMKBusiness.create(pgrp.setCodGRPImpresion(grpImp));
            }
        }
    }

    @Override
    protected void beforeDelete(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getId() == null || dto.getId().longValue() < 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            Long value = getDao().comprobarPaqueteEnUso(dto);
            if (value != null && value.longValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PAQUETE_MK_VAL_ELIMINAR, dto.getName(),
                        String.valueOf(value)));
            }
        } catch (SQLException sqle) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sqle);
        } catch (GossanMapperException gosex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gosex);
        }

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            PaqueteDominioMKDTO paqueteDominioMKDTO;
            Boolean paqueteEnDominio = false;

            for (DomainDTO item : user.getDominios()) {
                paqueteDominioMKDTO = new PaqueteDominioMKDTO();
                paqueteDominioMKDTO.setPaquete(dto);
                paqueteDominioMKDTO.setDominio(item.getId());
                if (!paqueteDominioMKBusiness.find(paqueteDominioMKDTO).isEmpty()) {
                    paqueteEnDominio = true;
                    break;
                }
            }

            if (!paqueteEnDominio) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
            }
        }

        PaqueteServicioMKDTO filtroServ = new PaqueteServicioMKDTO();
        filtroServ.setPaquete(dto);
        paqueteServicioMKBusiness.borrarPorPaquete(filtroServ);

        PaqueteAgrupacionesMKDTO filtroAgrupacion = new PaqueteAgrupacionesMKDTO();
        filtroAgrupacion.setPaquete(dto);
        paqueteAgrupacionesMKBusiness.borrarPorPaquete(filtroAgrupacion);

        paqueteIncidenciaMKBusiness.delete(new PaqueteIncidenciaMKDTO().setIdObject(dto.getId()));

        PaqueteDominioMKDTO paqueteDominioMKDTO = new PaqueteDominioMKDTO();
        paqueteDominioMKDTO.setPaquete(dto);
        paqueteDominioMKBusiness.delete(paqueteDominioMKDTO);
    }

    @Override
    protected PaquetesMKDTO beforeFind(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFind(dto);

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            dto.setListadoDominio(user.getDominios());
        }

        return dto;
    }

    @Override
    public List<PaquetesMKDTO> findAll(PaquetesMKDTO dto) throws BusinessException, RuleException, ApiException {
        PaquetesMKDTO vDto = new PaquetesMKDTO();

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            vDto.setListadoDominio(user.getDominios());
        }
        return super.find(vDto); // Utilizamos el find para poder filtrar por el dominio
    }

    @Override
    protected void beforeFindById(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFindById(dto);

        GosUserDTO user = contextApp.getUser();
        ;
        if (user != null && !user.getDominios().isEmpty()) {
            dto.setListadoDominio(user.getDominios());
        }
    }

    @Override
    public List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAgrupacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerPaquetes4Agrupacion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validate(PaquetesMKDTO dto) throws ApiException {
        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "name"));

        if (dto.getFecDesde() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde"));

        if (dto.getProducto() == null || dto.getProducto().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "producto"));

        if (dto.getIndMostrar() == null) {
            dto.setIndMostrar(1);
        }

        if (dto.getIndTelefonia() == null) {
            dto.setBoolTelefonia(false);
        }

        if (dto.getTasaAutodeclaracion() == null) {
            dto.setBoolTasaAutodeclaracion(false);
        }

        dto.setName(StringUtils.trim(dto.getName()));
    }
}