package es.gossan.be.app.re.informes.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.re.informes.mapper.LogReportingMapper;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.re.informes.LogReportDTO;

@Component("logReportingBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LogReportingBusiness implements ILogReportingBusiness {

    @Autowired
    @Qualifier("logReportingDAO")
    private LogReportingMapper dao;

    @Override
    public void addTrace(LogReportDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumIni()) || StringUtils.isBlank(dto.getNumFin()) || StringUtils.isBlank(dto.getTxtNombre())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            dto.setFecEjecucion(new Date());
            dao.trace(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the dao
     */
    public LogReportingMapper getDao() {
        return dao;
    }

    /**
     * @param dao
     *            the dao to set
     */
    public void setDao(LogReportingMapper dao) {
        this.dao = dao;
    }

}
