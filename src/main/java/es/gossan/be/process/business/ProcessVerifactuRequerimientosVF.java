package es.gossan.be.process.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.FacturaBICriterialDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.it.verifactu.RequerimientoVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RequerimientoVFValuesDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Component
@RequestScope
public class ProcessVerifactuRequerimientosVF
        extends ManagedAsyncProcess<RequerimientoVFCriteriaDTO, RequerimientoVFValuesDTO, FacturaBIDTO, FacturaBIDTO, FailedItemDTO<FacturaBIDTO>> {

    private final IFacturaBIBusiness facturaBIBusiness;
    private final INumSerieBIBusiness numSerieBIBusiness;
    protected IUtilsMessages utilsMessages;

    @Autowired
    ProcessVerifactuRequerimientosVF( //
            IContextApp contextApp, //
            IFacturaBIBusiness facturaBIBusiness, //
            INumSerieBIBusiness numSerieBIBusiness, //
            IUtilsMessages utilsMessages //
    ) {
        super(ProcessVerifactuRequerimientosVF.class.getName() + "." + contextApp.getProfile().name());
        this.facturaBIBusiness = facturaBIBusiness;
        this.numSerieBIBusiness = numSerieBIBusiness;
        this.utilsMessages = utilsMessages;
    }

    @Override
    protected void processItem(FacturaBIDTO facturaBIDTO, RequerimientoVFValuesDTO values) throws BusinessException, ApiException, RuleException {

        if (values == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "dto"));
        }

        if (values.getVerifactuRefRequerimiento() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_PROCESOS_REQUERIMIENTOS_FIELD_REF_REQUERIMIENTO));

        try {
            facturaBIDTO.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
            facturaBIDTO.setVerifactuRefRequerimiento(values.getVerifactuRefRequerimiento());
            facturaBIBusiness.actualizarVerifactuRequerimientoEstado(facturaBIDTO);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected List<FacturaBIDTO> getItems(RequerimientoVFCriteriaDTO filter) throws BusinessException, ApiException, RuleException {
        if (filter == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "dto"));
        }

        if (filter.getFecDesde() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde"));
        }

        if (filter.getFecHasta() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecHasta"));
        }

        if (filter.getEmpresa() == null || filter.getEmpresa().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "empresa"));
        }

        try {
            List<FacturaBIDTO> listFactura = new ArrayList<>();

            NumSerieBIDTO numSerieCriteria = new NumSerieBIDTO();
            numSerieCriteria.setEmpresa(filter.getEmpresa());

            FacturaBICriterialDTO facturaCriteria = new FacturaBICriterialDTO();
            facturaCriteria.setIndPacobros(1);
            facturaCriteria.setFecEmisionDesde(filter.getFecDesde());
            facturaCriteria.setFecEmisionHasta(filter.getFecHasta());

            List<NumSerieBIDTO> listNumSerie = numSerieBIBusiness.find(numSerieCriteria);

            for (NumSerieBIDTO numSerie : listNumSerie) {
                facturaCriteria.setNumSerieBIDTO(numSerie);
                List<FacturaBIDTO> listFacturaFind = facturaBIBusiness.find(facturaCriteria);
                List<FacturaBIDTO> listFacturaFiltrada = filtrarFacturasPorTipo(listFacturaFind);
                listFactura.addAll(listFacturaFiltrada);
            }

            return listFactura;
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private List<FacturaBIDTO> filtrarFacturasPorTipo(List<FacturaBIDTO> result) {
        return result.stream().filter( //
                f -> f.getTipDocum() != null //
                        && (f.getTipDocum() == 2 || f.getTipDocum() == 5 || f.getTipDocum() == 6) //
                        && (f.getVerifactuRequerimientoEstado() == null
                                || f.getVerifactuRequerimientoEstado() == FacturaVerifactuComunicacionEstadoEnum.COMUNICADA_CON_INCIDENCIA
                                || f.getVerifactuRequerimientoEstado() == FacturaVerifactuComunicacionEstadoEnum.RECHAZADA) //
        ).toList();
    }

    @Override
    protected FailedItemDTO<FacturaBIDTO> getFailedItem(FacturaBIDTO facturaBIDTO, Exception excepcion) {
        // Mover a process
        FailedItemDTO<FacturaBIDTO> failedItemDTO = new FailedItemDTO<>();
        failedItemDTO.setObject(facturaBIDTO);

        String causa = (excepcion.getCause() != null) ? excepcion.getCause().toString() : "Sin causa";
        String mensaje = excepcion.getMessage() != null ? excepcion.getMessage() : "Mensaje no disponible";
        String error = "Causa: " + causa + " | Mensaje: " + mensaje;

        failedItemDTO.setException(error);
        return failedItemDTO;
    }
}
