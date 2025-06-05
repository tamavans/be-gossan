package es.gossan.be.tasks.business;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.ge.comunicaciones.ComunicacionesDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.app.ge.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.util.FSync;

@Component("avanzarIncidenciasBusiness")
@RequestScope
public class AvanzarIncidenciasBusiness implements ITasksBusiness {

    private static final String PARAMETRO_IS_BLANK = "Parámetro {}{} is blank.";

    private static final Logger logger = LoggerFactory.getLogger(AvanzarIncidenciasBusiness.class);

    private final IContextApp contextApp;
    private final IParamGSBusiness paramGSBusiness;
    private final IComunicacionesBusiness comunicacionesBusiness;

    @Autowired
    public AvanzarIncidenciasBusiness(//
            IContextApp contextApp, //
            IParamGSBusiness paramGSBusiness, //
            IComunicacionesBusiness comunicacionesBusiness //
    ) {
        super();
        this.contextApp = contextApp;
        this.paramGSBusiness = paramGSBusiness;
        this.comunicacionesBusiness = comunicacionesBusiness;
    }

    private static final FSync<ConnectionProfileEnum, ConnectionProfileEnum, Object> runSync = new FSync<>();

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            runSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {
                try {
                    logger.info("Inicio perfil {}.", connectionProfile.name());

                    ParamGSDTO param;
                    ComunicacionesDTO dto;

                    for (int i = 0; i < 100; i++) {
                        dto = new ComunicacionesDTO();

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_TRABAJO_ACTUAL.getKey() + i);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setCodTrabajoActual(Long.parseLong(StringUtils.trim(param.getValor())));
                        } else {
                            logger.info(PARAMETRO_IS_BLANK, FinalParamGSEnum.AIEBA_TRABAJO_ACTUAL.getKey(), i);
                            break;
                        }

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_TRABAJO_SIGUIENTE.getKey() + i);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setCodTrabajoSiguiente(Long.parseLong(StringUtils.trim(param.getValor())));
                        } else {
                            logger.info(PARAMETRO_IS_BLANK, FinalParamGSEnum.AIEBA_TRABAJO_SIGUIENTE.getKey(), i);
                            break;
                        }

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_NDIAS.getKey() + i);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setNumdias(Long.parseLong(StringUtils.trim(param.getValor())));
                        } else {
                            logger.info(PARAMETRO_IS_BLANK, FinalParamGSEnum.AIEBA_NDIAS.getKey(), i);
                            break;
                        }

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_BLOQUEO.getKey() + i);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setBloquear("1".equals(StringUtils.trim(param.getValor())) || "true".equals(StringUtils.trim(param.getValor())));
                        } else {
                            logger.info(PARAMETRO_IS_BLANK, FinalParamGSEnum.AIEBA_BLOQUEO.getKey(), i);
                            break;
                        }

                        try {
                            comunicacionesBusiness.avanzarIncidenciasEnBloque(dto);
                        } catch (BusinessException e) {
                            logger.info("Error en la iteracion : {} ......", i);
                            logger.error(e.getMessage(), e);
                        }
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                } finally {
                    logger.info("Fin perfil {}.", connectionProfile.name());
                }

                return null;
            });
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
