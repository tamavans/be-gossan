package es.gossan.be.process.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.ResultadoVerificacionVFDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IVerificacionAnomaliasVFBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Component
@RequestScope
public class ProcessVerifactuValidateRegistrosVF
        extends ManagedAsyncProcess<RegistroVFCriteriaDTO, BasicDTO, RegistroVFDTO, EventoVFDTO, FailedItemDTO<RegistroVFDTO>> {

    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IVerificacionAnomaliasVFBusiness verificarAnomaliasVF;
    protected IUtilsMessages utilsMessages;

    @Autowired
    ProcessVerifactuValidateRegistrosVF( //
            IContextApp contextApp, //
            IRegistrosVFBusiness registrosVFBusiness, //
            IVerificacionAnomaliasVFBusiness verificarAnomaliasVF, //
            IUtilsMessages utilsMessages //
    ) {
        super(ProcessVerifactuValidateRegistrosVF.class.getName() + "." + contextApp.getProfile().name());
        this.registrosVFBusiness = registrosVFBusiness;
        this.verificarAnomaliasVF = verificarAnomaliasVF;
        this.utilsMessages = utilsMessages;
    }

    @Override
    protected void processItem(RegistroVFDTO registroVF, BasicDTO values) throws BusinessException, ApiException {
        try {
            ResultadoVerificacionVFDTO resultadoVerificacionVF = verificarAnomaliasVF.verificar(registroVF);
            if (resultadoVerificacionVF.getListEventoVerificacion() != null && !resultadoVerificacionVF.getListEventoVerificacion().isEmpty()) {
                for (EventoVFDTO eventoVerificacion : resultadoVerificacionVF.getListEventoVerificacion()) {
                    // eliminar el evento anterior y el siguiente, para evitar que de error de recursividad
                    eventoVerificacion.setEventoAnterior(null);
                    eventoVerificacion.setEventoSiguiente(null);
                    addProcessedItem(eventoVerificacion);
                }
            }
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected List<RegistroVFDTO> getItems(RegistroVFCriteriaDTO filter) throws BusinessException, ApiException, RuleException {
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
            List<RegistroVFDTO> list = registrosVFBusiness.find(filter);
            if (list != null && !list.isEmpty()) {
                RegistroVFDTO[] array = list.toArray(new RegistroVFDTO[0]);
                EventoVFDTO eventoVF = verificarAnomaliasVF.generarEventoInicial(array);
                // eliminar el evento anterior y el siguiente, para evitar que de error de recursividad
                eventoVF.setEventoAnterior(null);
                eventoVF.setEventoSiguiente(null);
                addProcessedItem(eventoVF);
            }
            return list;
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected FailedItemDTO<RegistroVFDTO> getFailedItem(RegistroVFDTO registroVF, Exception excepcion) {
        FailedItemDTO<RegistroVFDTO> registroVFFailedDTO = new FailedItemDTO<>();
        registroVFFailedDTO.setObject(registroVF);

        String causa = (excepcion.getCause() != null) ? excepcion.getCause().toString() : "Sin causa";
        String mensaje = excepcion.getMessage() != null ? excepcion.getMessage() : "Mensaje no disponible";
        String error = "Causa: " + causa + " | Mensaje: " + mensaje;

        registroVFFailedDTO.setException(error);
        return registroVFFailedDTO;
    }
}
