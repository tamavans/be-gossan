package es.gossan.be.clients.emagina.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.clients.emagina.InfoContratacion;

public interface IEmaginaFinesDeSemanaBusiness {

    void actualizarContratacionDiaria() throws RuleException, BusinessException, ApiException;

    void contratacionServicioDiario(InfoContratacion info) throws RuleException, BusinessException, ApiException;

    void anularDiasContratados(InfoContratacion info) throws RuleException, BusinessException, ApiException;

    List<InfoContratacion> recuperarInformacionPaquete(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException;
}
