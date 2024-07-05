package es.gossan.be.app.bi.facturacion.business;

import es.gossan.be.app.bi.facturacion.mapper.AbonadosBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadosBIBusiness extends IBasicBusiness<AbonadosBIDTO, AbonadosBIMapper> {

    void modificarFacturaInmediata(AbonadosBIDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(AbonadosBIDTO dto) throws BusinessException;

    void baja(AbonadosBIDTO dto) throws BusinessException;

    void rehabilitar(AbonadosBIDTO dto) throws BusinessException;

    void anularBaja(AbonadosBIDTO dto) throws BusinessException;

    void desinstalar(AbonadosBIDTO dto) throws BusinessException, RuleException;
}