package es.gossan.be.app.it.verifactu;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.verifactu.IRemitirComunicacionBusiness.Response;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component
@RequestScope
@Transactional(rollbackFor = { BusinessInternalException.class, TrazabilidadException.class,
        ServiceException.class }, propagation = Propagation.REQUIRED)
public class RegistrarAltaRemitirComunicacionesBusiness implements IRegistrarAltaRemitirComunicacionesBusiness {

    private final IRegistrarBusiness registrarAltaBusiness;
    private final IGenerarComunicacionBusiness generarComunicacionBusiness;
    private final IRemitirComunicacionBusiness remitirComunicacionBusiness;

    @Autowired
    public RegistrarAltaRemitirComunicacionesBusiness(//
            IRegistrarBusiness registrarAltaBusiness, //
            IGenerarComunicacionBusiness generarComunicacionesBusiness, ////
            IRemitirComunicacionBusiness remitirComunicacionBusiness //
    ) {
        this.registrarAltaBusiness = registrarAltaBusiness;
        this.generarComunicacionBusiness = generarComunicacionesBusiness;
        this.remitirComunicacionBusiness = remitirComunicacionBusiness;
    }

    public List<Response> doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException, ServiceException {

        if (empresa == null || empresa.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "empresa"));

        if (proceso == VerifactuProcesoEnum.REGISTRO)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "proceso", proceso.name()));

        List<Response> listRespose = new ArrayList<>();

        List<RegistroVFDTO> listRegistroForComunicar;

        listRegistroForComunicar = registrarAltaBusiness.doAction(empresa, proceso);

        while (!listRegistroForComunicar.isEmpty()) {
            ComunicacionVFDTO comunicacionForRemitir = generarComunicacionBusiness.doAction(empresa, proceso, listRegistroForComunicar);

            listRespose.add(remitirComunicacionBusiness.doAction(comunicacionForRemitir));

            listRegistroForComunicar = registrarAltaBusiness.doAction(empresa, proceso);
        }

        return listRespose;
    }

}
