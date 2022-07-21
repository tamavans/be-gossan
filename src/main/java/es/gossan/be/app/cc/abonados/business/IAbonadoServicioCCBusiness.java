package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.be.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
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
     * aplica la baja lógica a un servicio dado su codigo e identificador del abonado.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    void bajaServicioAbonado(AbonadoServicioCCDTO dto) throws BusinessException;

    /**
     * Servicios contratados por el Abonados en disposición de baja, obligatorio informar id abonado y fecha baja.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoServicioCCDTO> obtenerServiciosBajaAbonado(AbonadoServicioCCDTO dto) throws BusinessException;

    /**
     * Recupera la baja de los servicios abonados, registra las operaciones en QE_OPERACIONES
     * 
     * @param dto
     *            será obligatorio los campos abonado.id, abonado.codSec
     * @throws BusinessException
     */
    void anularBajaAbonadoServicios(AbonadoServicioCCDTO dto) throws BusinessException, RuleException;

    /**
     * rehabilitar servicios de abonados
     * 
     * @param dto
     * @throws BusinessException
     */
    void rehabilitarServicios(AbonadoServicioCCDTO dto) throws BusinessException, RuleException;

    /**
     * devuelve todos los servicios del abonado vigentes y no vigentes.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(AbonadoServicioCCDTO dto) throws BusinessException;

    Long validarBonificaionOnly(AbonadoServicioCCDTO dto) throws BusinessException;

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

    Date getDefaultFecHasta(AbonadoServicioCCDTO dto) throws BusinessException;

}