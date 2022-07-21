package es.gossan.be.app.bi.process.business;

import es.gossan.be.app.bi.process.dto.ProcessDTO;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;

public interface IProcessBusiness {

    /**
     * Los parametros se vuelcan en el mismo orden que están contenidos en data.
     * 
     * Paramtros q debe contener datos: sCodCliente, sCodCliente_P, sCodPeriodo, sCodCiclo, sFechaDesde, sFechaHasta, sIndAlta, sIndActuacion,
     * sIndFormaPago, sNumFormaPago, sIndFiscal, sNombre, sApellido, sLastApellido, sCalle, sCP, sCodProvincia, sCodLocalidad, sCodPais, sCatImp,
     * sIndImpresion, sIndFacturable, sDiasVenc, sCDescuento, sCodCatCliente, sCodGrpImpresion, sCodTipCliente, sTipoFactura, sNumEjecucion,
     * sFechaEmision, sFechaVencimiento, sNumFactInterno, sIndSimulacion, sNumFactura
     * 
     * @param processDTO
     * @return Devuelve -1 en caso de error.
     * @throws BusinessException
     * @throws ApiException
     */
    long enviarFacturas(ProcessDTO processDTO) throws BusinessException, ApiException;
}
