package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.app.cc.abonados.mapper.AbonadoAtributoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon *
 */

public interface IAbonadoAtributoCCBusiness extends IBasicBusiness<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper> {

    /**
     * Persiste la información en base de datos. Si el objeto existe y no tiene historico lo actualiza, en el resto de casos lo crea.
     * 
     * @param dto
     *            objeto a persistir.
     * @return objeto persistido.
     * @throws BusinessException
     *             Error de sistema.
     * @throws RuleException
     *             Error de validación.
     * @throws ApiException
     */
    AbonadoAtributoCCDTO persistir(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Obtiene el listado de atributos de un usuario.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException;

    /**
     * Obtiene el historico de atributos dado un id de cliente y atributo.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException;

    List<AbonadoAtributoCCDTO> obtenerContratosPortabilidadesMasMovil() throws BusinessException;
}