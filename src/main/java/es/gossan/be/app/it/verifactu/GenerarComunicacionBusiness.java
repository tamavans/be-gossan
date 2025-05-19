package es.gossan.be.app.it.verifactu;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GenerarComunicacionBusiness implements IGenerarComunicacionBusiness {

    private final IComunicacionesVFBusiness comunicacionesVFBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;

    @Autowired
    public GenerarComunicacionBusiness(//
            IComunicacionesVFBusiness comunicacionesVFBusiness, //
            IRegistrosVFBusiness registrosVFBusiness //
    ) {
        this.comunicacionesVFBusiness = comunicacionesVFBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
    }

    public ComunicacionVFDTO doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, List<RegistroVFDTO> listRegistroForComunicar)
            throws BusinessException, RuleException, ApiException {

        if (empresa == null || empresa.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "empresa"));

        if (proceso == VerifactuProcesoEnum.REGISTRO)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "proceso", proceso.name()));

        if (listRegistroForComunicar == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "listRegistroForComunicar"));

        // Verificamos que los registros a comunicar corresponde al proceso y empresa indicada
        for (RegistroVFDTO registroLoop : listRegistroForComunicar) {
            if (registroLoop.getProceso() != proceso)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Registro con proceso no válido");

            if (registroLoop.getEmpresa().compareTo(empresa) != 0)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Registro con empresa no válido");
        }

        ComunicacionVFDTO comunicacion = generarComunicacion(empresa, proceso);

        for (RegistroVFDTO registroLoop : listRegistroForComunicar) {
            registroLoop.setComunicacion(comunicacion);

            registrosVFBusiness.modify(registroLoop);
        }

        return comunicacion;
    }

    private ComunicacionVFDTO generarComunicacion(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException {
        ComunicacionVFDTO comunicacion = new ComunicacionVFDTO();

        comunicacion.setFecha(new Date());
        comunicacion.setEmpresa(empresa);
        comunicacion.setProceso(proceso);
        comunicacion.setRespuestaProcesada(false);

        return comunicacionesVFBusiness.create(comunicacion);
    }
}
