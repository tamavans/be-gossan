package es.gossan.be.app.cc.abonados.business;

import java.io.Serializable;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

public interface CambiaAbonadosCCBusiness extends Serializable {

    void cambiarAbonoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException;
}
