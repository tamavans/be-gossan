package es.gossan.be.app.cc.abonados.business;

import java.util.List;

import es.gossan.be.app.cc.abonados.mapper.AbonadoArticuloCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadoArticuloCCBusiness extends IBasicBusiness<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper> {

    void actualizarProcesoEnvio(AbonadoArticuloCCDTO abonado) throws BusinessException, ApiException;

    List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException;

    List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException;
}