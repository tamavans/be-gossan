package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.AbonadosServicioBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IAbonadosServicioBIBusiness extends IBasicBusiness<AbonadosServicioBIDTO, AbonadosServicioBIMapper> {

    List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws BusinessException;

    void altaSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void modificarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws BusinessException;

    void rehaiblitarProrrateo(AbonadosServicioBIDTO dto) throws BusinessException;

    void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws BusinessException;

    AbonadosServicioBIDTO findCCMatch(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws BusinessException;

    void cerrarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

}