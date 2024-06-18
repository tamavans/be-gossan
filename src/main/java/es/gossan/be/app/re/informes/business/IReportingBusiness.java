package es.gossan.be.app.re.informes.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.core.StreamDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IReportingBusiness {

    /*
     * Dado un XML Parsea un xml
     */
    ReportingDTO obtenerParametros(ReportingDTO dto) throws BusinessException, ApiException;

    StreamDTO generarInforme(ReportingDTO dto) throws BusinessException, RuleException, ApiException;

    StreamDTO generarRecibo(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException, ApiException;

}
