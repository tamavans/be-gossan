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
public class GenerarComunicacionesBusiness {

    private final IComunicacionesVFBusiness comunicacionesVFBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;

    @Autowired
    public GenerarComunicacionesBusiness(//
            IComunicacionesVFBusiness comunicacionesVFBusiness, //
            IRegistrosVFBusiness registrosVFBusiness //
    ) {
        this.comunicacionesVFBusiness = comunicacionesVFBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
    }

    public void doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso) throws BusinessException, RuleException, ApiException {

        if (empresa == null || empresa.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "empresa"));

        if (proceso == VerifactuProcesoEnum.REGISTRO)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "proceso", proceso.name()));

        RegistroVFDTO registroFilter = new RegistroVFDTO();

        registroFilter.setEmpresa(empresa);
        registroFilter.setProceso(proceso);

        List<RegistroVFDTO> listRegistroForComunicar = registrosVFBusiness.forComunicar(registroFilter);

        while (!listRegistroForComunicar.isEmpty()) {
            ComunicacionVFDTO comunicacion = generarComunicacion(empresa, proceso);

            for (RegistroVFDTO registroLoop : listRegistroForComunicar) {
                registroLoop.setComunicacion(comunicacion);

                registrosVFBusiness.modify(registroLoop);
            }

            listRegistroForComunicar = registrosVFBusiness.forComunicar(registroFilter);
        }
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
