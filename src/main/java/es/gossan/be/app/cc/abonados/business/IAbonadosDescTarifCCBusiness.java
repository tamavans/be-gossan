package es.gossan.be.app.cc.abonados.business;

import java.util.List;

import es.gossan.be.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadosDescTarifCCBusiness extends IBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper> {
    List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException;

    List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException;
}
