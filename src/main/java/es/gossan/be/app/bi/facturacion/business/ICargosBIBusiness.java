package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.CargosBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICargosBIBusiness extends IBasicBusiness<CargosBIDTO, CargosBIMapper> {

    void createAll(List<CargosBIDTO> newCargos) throws BusinessException, RuleException, ApiException;

    /**
     * Elimina los cargos causado por la baja del abonado.
     * 
     * @param dto
     * @throws BusinessException
     */
    void rehabilitarAbonadoCargos(CargosBIDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(CargosBIDTO dto) throws BusinessException;
}