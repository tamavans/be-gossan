package es.gossan.be.app.cc.abonados.business;

import java.util.Date;
import java.util.List;

import es.gossan.be.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadoServicioCCBusiness extends IBasicBusiness<AbonadoServicioCCDTO, AbonadoServicioCCMapper> {

    /**
     * Obtiene el listado de servicios de un abonado que estan vigentes
     * 
     * @param dto
     * @return
     */
    List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(AbonadoServicioCCDTO dto) throws RuleException, BusinessException;

    /**
     * Realiza al suspensión del aboando en el periodo indicado
     * 
     * @param dto
     *            será obligatorios el id abonado, fecha desde y fecha hasta.
     * @throws RuleException
     *             si llegan los datos obligatorios informados o la fecha hasta es inferior a desde
     * @throws BusinessException
     *             si no se informa el código de abonado o se produce un error interno.
     */
    void altaSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException;

    void altaSuspension(List<AbonadoServicioCCDTO> list) throws RuleException, BusinessException, ApiException;

    void eliminarSuspensionesVigenteYFuturas(AbonadoServicioCCDTO dto) throws BusinessException;

    void cerrarSuspension(AbonadoServicioCCDTO dto) throws BusinessException;

    /**
     * actualiza una suspensión.
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    void actualizarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException;

    /**
     * devuelve la lista de suspensiones dado un codigo de abonado
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<AbonadoServicioCCDTO> buscarSuspension(AbonadoServicioCCDTO dto) throws BusinessException;

    /**
     * eliminarSuspension
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    void eliminarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException;

    /**
     * devuelve todos los servicios del abonado vigentes y no vigentes.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(AbonadoServicioCCDTO dto) throws BusinessException;

    void deleteServiciosNoVinculados(AbonadoServicioCCDTO dto) throws BusinessException;

    Long obtenerCiclosPendientes(AbonadoServicioCCDTO dto) throws BusinessException;

    /**
     * elimina las suspensiones de un abonado
     * 
     * @param dto
     * @throws BusinessException
     */
    void eliminarSuspensiones(AbonadoServicioCCDTO dto) throws BusinessException;

    List<AbonadoServicioCCDTO> findBasic(AbonadoServicioCCDTO dto) throws BusinessException;

    List<AbonadoServicioCCDTO> findRequiredServices(AbonadoServicioCCDTO dto) throws BusinessException;

    Date getDefaultFecHasta(AbonadoServicioCCDTO dto) throws BusinessException, ApiException;

}