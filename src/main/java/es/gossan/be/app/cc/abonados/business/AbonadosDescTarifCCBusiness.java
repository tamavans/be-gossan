package es.gossan.be.app.cc.abonados.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;

@Component("abonadosDescTarifCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosDescTarifCCBusiness extends AdapterBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper>
        implements IAbonadosDescTarifCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 8009382843768900923L;

    private static final String ABONADO = "abonado";
    private static final String ABONADO_ID = "abonado.id";
    private static final String ABONADO_FEC_DESDE = "abonado.fecDesde";

    @Override
    @Autowired(required = true)
    public void setDao(AbonadosDescTarifCCMapper abonadosDescTarifCCDAO) {
        super.setDao(abonadosDescTarifCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected AbonadosDescTarifCCDTO doModify(AbonadosDescTarifCCDTO dto) throws BusinessInternalException {
        AbonadosDescTarifCCDTO original = doFindById(dto);
        if (!original.equals(dto)) {
            return super.doModify(dto);
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getAbonado() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getAbonado().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getAbonado().getFecDesde() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO_FEC_DESDE),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            return getDao().descuentosPorFechas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getAbonado() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getAbonado().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            return getDao().obtenerDescuentosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}