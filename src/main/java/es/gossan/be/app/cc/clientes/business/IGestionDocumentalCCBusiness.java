package es.gossan.be.app.cc.clientes.business;

import java.util.List;

import es.gossan.be.app.cc.clientes.mapper.GestionDocumentalCCMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalMailDTO;
import es.gossan.common.dto.core.StreamDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IGestionDocumentalCCBusiness extends IBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper> {

    List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException;

    void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException;

    void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException, ApiException;

    StreamDTO getFile(GestionDocumentalCCDTO dto);

    StreamDTO getFile(GestionDocumentalCCDTO dto, String contentType);

    void sendFile(GestionDocumentalMailDTO mailRequest) throws RuleException, BusinessException;

    List<GestionDocumentalCCDTO> obtenerDocumentosMigracion(GestionDocumentalCCDTO dto) throws BusinessException;

    boolean existsFile(GestionDocumentalCCDTO dto) throws BusinessException;
}