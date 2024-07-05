package es.gossan.be.app.cc.abonados.business;

import java.util.Date;

import es.gossan.be.app.cc.abonados.mapper.PenalizacionAbonadoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPenalizacionAbonadoCCBusiness extends IBasicBusiness<PenalizacionAbonadoCCDTO, PenalizacionAbonadoCCMapper> {

    boolean exists(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException;

    Double calcularImportePenalizacion(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException, ApiException;

    Double calcularImportePenalizacionSinImpuestos(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException, ApiException;

    Date calcularFechaFinPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException;

    Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto, Date fecha) throws BusinessException;

    Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException;

    Long diasTotalesPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException;

}