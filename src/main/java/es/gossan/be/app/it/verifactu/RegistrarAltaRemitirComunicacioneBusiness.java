package es.gossan.be.app.it.verifactu;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.verifactu.IRemitirComunicacionBusiness.Response;
import es.gossan.be.app.it.verifactu.RegistrarAltaBusiness.RegistrarAltaDTO;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component
@RequestScope
@Transactional(rollbackFor = { BusinessInternalException.class, TrazabilidadException.class,
        ServiceException.class }, propagation = Propagation.REQUIRED)
public class RegistrarAltaRemitirComunicacioneBusiness implements IRegistrarAltaRemitirComunicacioneBusiness {

    private final IRegistrarBusiness registrarAltaBusiness;
    private final IGenerarComunicacionBusiness generarComunicacionBusiness;
    private final IRemitirComunicacionBusiness remitirComunicacionBusiness;

    @Autowired
    public RegistrarAltaRemitirComunicacioneBusiness(//
            IRegistrarBusiness registrarAltaBusiness, //
            IGenerarComunicacionBusiness generarComunicacionesBusiness, ////
            IRemitirComunicacionBusiness remitirComunicacionBusiness //
    ) {
        this.registrarAltaBusiness = registrarAltaBusiness;
        this.generarComunicacionBusiness = generarComunicacionesBusiness;
        this.remitirComunicacionBusiness = remitirComunicacionBusiness;
    }

    /**
     * Genera el registro para VeriFactu de hasta 1000 facturas y las comunica a AET.
     * 
     * @return Lista de registros generados.
     */
    @Override
    public List<Response> doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException, ServiceException {

        Objects.requireNonNull(empresa, "empresa");
        Objects.requireNonNull(proceso, "proceso");

        List<Response> listRespose = new ArrayList<>();

        RegistrarAltaDTO registrarAltaDto = registrarAltaBusiness.doAction(empresa, proceso);

        if (!registrarAltaDto.getRegistros().isEmpty()) {
            ComunicacionVFDTO comunicacionForRemitir = generarComunicacionBusiness.doAction(empresa, proceso, registrarAltaDto.getRegistros(),
                    registrarAltaDto.getRefRequerimiento(), registrarAltaDto.getFinRequerimiento());

            listRespose.add(remitirComunicacionBusiness.doAction(comunicacionForRemitir));
        }

        return listRespose;
    }

}
