package es.gossan.be.app.cc.abonados.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

public interface CambiaAbonadosCCBusiness extends Serializable {

    /**
     * @param dto
     *            <ul>
     *            <li>id - Identificador de abonado a cambiar de cliente</li>
     *            <li>cliente.id - Identificador de cliente destino del abonado</li>
     *            </ul>
     */
    void cambiarAbonadoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * @param listDto
     *            <ul>
     *            <li>item.id - Identificador de abonado a cambiar de cliente</li>
     *            <li>item.cliente.id - Identificador de cliente al que se cambiará el abonado</li>
     *            </ul>
     */
    void cambiarAbonadoCliente(List<AbonadosCCDTO> listDto) throws BusinessException, RuleException, ApiException;
}
