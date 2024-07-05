package es.gossan.be.app.ra.tarificacion.business;

import java.util.List;

import es.gossan.be.app.ra.tarificacion.mapper.DescuLlamadaMKRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDescuLlamadaMKRABusiness extends IBasicBusiness<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper> {

    List<String> obtenerPrefijos() throws BusinessException;
}