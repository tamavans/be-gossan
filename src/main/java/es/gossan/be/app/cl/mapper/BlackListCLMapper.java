package es.gossan.be.app.cl.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;

/** * Contiene las operaciones básicas de la capa de persistencia para el dominio BlackListCL. * * @author jmsanchezmartagon * */
public interface BlackListCLMapper extends BaseMapperInterface<BlackListCLDTO> {
    /**
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<BlackListCLDTO> identificacionFiscalUnica(BlackListCLDTO dto) throws SQLException, GossanMapperException;

    List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws SQLException, GossanMapperException;
}