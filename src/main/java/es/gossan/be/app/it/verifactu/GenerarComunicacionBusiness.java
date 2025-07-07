package es.gossan.be.app.it.verifactu;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.helpers.validations.ValidationUtils;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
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

    /**
     * Genera una comunicación para remitir los registros a comunicar y asociada cada registro con la comunicación.
     * 
     * @return Comunicación a comunicar a la AET.
     */
    @Override
    public ComunicacionVFDTO doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, List<RegistroVFDTO> listRegistroForComunicar,
            String refRequerimiento, Boolean finRequerimiento) throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(empresa, "empresa");
        Objects.requireNonNull(proceso, "proceso");
        ValidationUtils.requireNotEmpty(listRegistroForComunicar, "listRegistroForComunicar");

        if (proceso == VerifactuProcesoEnum.REQUERIMIENTO) {
            ValidationUtils.requireNonBlank(refRequerimiento, "refRequerimiento");
            Objects.requireNonNull(finRequerimiento, "finRequerimiento");
        }

        if (proceso == VerifactuProcesoEnum.REGISTRO)
            throw new IllegalArgumentException(String.format("proceso=%s", proceso.name()));

        // Verificamos que los registros a comunicar corresponde al proceso y empresa indicada
        for (RegistroVFDTO registroLoop : listRegistroForComunicar) {
            if (registroLoop.getProceso() != proceso)
                throw new IllegalArgumentException("Registro con proceso no válido");

            if (registroLoop.getEmpresa().compareTo(empresa) != 0)
                throw new IllegalArgumentException("Registro con empresa no válido");
        }

        ComunicacionVFDTO comunicacion = generarComunicacion(empresa, proceso, refRequerimiento, finRequerimiento);

        for (RegistroVFDTO registroLoop : listRegistroForComunicar) {
            registroLoop.setComunicacion(comunicacion);

            registrosVFBusiness.modify(registroLoop);
        }

        return comunicacion;
    }

    /**
     * Crea una comunicación y realiza la persistencia en base de datos.
     * 
     * @return La comunicación generada.
     */
    private ComunicacionVFDTO generarComunicacion(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, String refRequerimiento,
            Boolean finRequerimiento) throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(empresa, "empresa");
        Objects.requireNonNull(empresa, "empresa.id");
        Objects.requireNonNull(proceso, "proceso");

        ComunicacionVFDTO comunicacion = new ComunicacionVFDTO();

        comunicacion.setFecha(new Date());
        comunicacion.setEmpresa(empresa);
        comunicacion.setProceso(proceso);
        comunicacion.setRespuestaProcesada(false);
        comunicacion.setRefRequerimiento(refRequerimiento);
        comunicacion.setFinRequerimiento(finRequerimiento);

        return comunicacionesVFBusiness.create(comunicacion);
    }
}
