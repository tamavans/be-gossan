package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;

public interface IRecepcionDevBancariasBusiness {

    /**
     * leer fichero CSB Norma 19, Rechazos SEPA y Devoluciones SEPA
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<ErroresRecepcionCSBDTO> leerFichero(GenCSBSEPADTO dto) throws RuleException, BusinessException;
}
