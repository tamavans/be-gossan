package es.gossan.be.app.co.cajas.business;

import es.gossan.be.app.co.cajas.mapper.CajasCOMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICajasCOBusiness extends IBasicBusiness<CajasCODTO, CajasCOMapper> {

    boolean operacionesEnCurso(CajasCODTO dto) throws BusinessException;

    CajasCODTO cajaActiva() throws BusinessException, RuleException, ApiException;

    boolean bloquearCaja(Long codCaja);

    void liberarCaja(Long codCaja);

    boolean estaBloqueada(Long codCaja);
}