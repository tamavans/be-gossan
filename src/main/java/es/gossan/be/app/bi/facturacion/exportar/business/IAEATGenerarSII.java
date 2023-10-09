package es.gossan.be.app.bi.facturacion.exportar.business;

import java.util.List;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.it.aeat.sii.v1_1.ClaveTipoComunicacionType;
import es.gossan.it.aeat.sii.v1_1.SuministroLRFacturasEmitidas;

public interface IAEATGenerarSII {

    SuministroLRFacturasEmitidas generar(ClaveTipoComunicacionType tipoComunicacion, EmpresaBIDTO empresa, int idFicheroSii,
            List<FacturaBIDTO> facturas) throws BusinessException, ApiException;
}
