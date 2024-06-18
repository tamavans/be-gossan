package es.gossan.be.app.ge.comunicaciones.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.ge.comunicaciones.ComunicacionesDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarAlarmasDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosConsultaDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsConsultaDTO;

public interface IComunicacionesBusiness {

    long generarComunicacionesDevoluciones() throws BusinessException, RuleException, ApiException;

    long avanzarIncidenciasEnBloque(ComunicacionesDTO dto) throws BusinessException;

    void enviarAlarmas(EnviarAlarmasDTO dto);

    boolean isActiveProcEnvioAlarmas();

    void enviarCorreosConsulta(EnviarCorreosConsultaDTO dto);

    void enviarSmsConsulta(EnviarSmsConsultaDTO dto);

    void enviarSmsBuscador(EnviarSmsBuscadorDTO dto);

    void enviarCorreosBuscador(EnviarCorreosBuscadorDTO dto);

    void notificarPago(CarteraCODTO cartera);
}
