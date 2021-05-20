package es.gossan.be.app.ra.llamadas.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.AnomaliaRAMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;

@Component("anomaliaRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AnomaliaRABusiness extends AdapterBasicBusiness<AnomaliaRADTO, AnomaliaRAMapper> implements IAnomaliaRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 142673854653136317L;

    @Autowired
    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;
    @Autowired
    private IAcumuladoRABusiness acumuladoRABusiness;
    @Autowired
    private ILlamadaRABusiness llamadaRABusiness;

    @Override
    @Autowired(required = true)
    public void setDao(AnomaliaRAMapper anomaliaRADAO) {
        super.setDao(anomaliaRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void crearAnomaliaCliente(AnomaliaRADTO dto) throws BusinessException {
        if (dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta el parametro codigo de cliente");
        }
        try {
            this.getDao().crearAnomaliaCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void prepararRetasa(AnomaliaRADTO dto) throws BusinessException {

        if (dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta el parametro codigo de cliente");
        }

        try {
            // no retasan tipso de llamadas entre 10 y 19 incluidos
            crearAnomaliaCliente(dto);

            LlamadaRADTO llamada = new LlamadaRADTO();
            llamada.setCodCliente(dto.getCodCliente());
            llamada.setCodCarrier(dto.getCodCarrier());
            llamadaRABusiness.delete(llamada);
            llamada = null;

            AcumuladoRADTO acumulado = new AcumuladoRADTO();
            acumulado.setCodCliente(dto.getCodCliente());
            acumulado.setCodOperador(dto.getCodCarrier());
            acumuladoRABusiness.delete(acumulado);
            acumulado = null;

            BolsasMinutosRADTO bolsa = new BolsasMinutosRADTO();
            bolsa.setCodCliente(dto.getCodCliente());
            bolsasMinutosRABusiness.delete(bolsa);
            bolsa = null;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int prepararRetasaPorBloques(AnomaliaRADTO dto) throws BusinessException {
        try {
            return this.getDao().prepararRetasaPorBloques(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AnomaliaRADTO> obtenerCarriers(AnomaliaRADTO dto) throws BusinessException {
        try {
            // select DISTINCT(COD_CARRIER) AS COD_CARRIER from RA_ANOMALIA;
            return this.getDao().obtenerCarriers(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Date findIniLlamada(AnomaliaRADTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumMovil1())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findIniLlamada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long consultaTotalAnomalias(AnomaliaRADTO dto) throws BusinessException {
        try {
            return getDao().consultaTotalAnomalias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException {
        try {
            return getDao().consultaAgrupadaAnomalias(new AnomaliaRADTO());
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}