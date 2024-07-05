package es.gossan.be.app.sp.incidencias.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasPasosSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasPasosSPBusiness extends IBasicBusiness<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper> {

    /**
     * crear una incidencia identica a la facilitada por codIncidencia aumentando el codseq.
     * 
     * @param dto
     * @throws BusinessException
     */
    void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws BusinessException;

    /**
     * Avanza la incidencia e inserta un registro actualizado en incidencias asignaciones.
     * 
     * @param dto
     * @throws BusinessException
     */
    void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException;

    /**
     * devuelve un listado de incidencias por tipo de trabajo.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws BusinessException;

    Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws BusinessException;

    void lanzarNotificaciones(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException, ApiException;

    void lanzarNotificaciones(IncidenciasPasosSPDTO dto, String preSubject) throws BusinessException, RuleException, ApiException;

    void loadExtraData(List<IncidenciasPasosSPDTO> list, int ini, int max) throws BusinessException;

    byte[] generarParteConFirma(Long codIncidencia, byte[] firma) throws BusinessException, RuleException, ApiException;

    byte[] generarInforme(String informe, Long codIncidencia) throws BusinessException, RuleException, ApiException;

    Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> searchTech(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException;

    Date maxFecIntroduccion() throws GossanMapperException, SQLException;

    Date minFecIntroduccion() throws GossanMapperException, SQLException;

}