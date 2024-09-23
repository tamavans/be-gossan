package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_COLLECTION)
public class ControllerCOCollection {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCollection.class);

    @Autowired
    private ICollectionCOBusiness collectionCOBusiness;

    @Autowired
    private IUtilsMessages utilsMessages;

    @PostMapping(path = "/desaplicar-pago")
    public long bfnDesAplicarPago(@RequestBody CollectionsCODTO dto) {
        try {
            if (dto.getCodIntroCartera() == null) {
                throw new UnprocessableEntity(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codIntroCartera"));
            }
            return collectionCOBusiness.desaplicarPago(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/refinanciar-deuda")
    public Double refinanciarDeuda(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.refinanciarDeuda(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/pagar-deuda")
    public Long vfnPagos(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.vfnPagos(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/ingreso-a-cuenta")
    public Long ingresoACuenta(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.ingresoACuenta(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/amortizar")
    public Double amortizar(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.amortizar(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
