package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/collection")
public class ControllerCOCollection {

    private static final Logger logger = Logger.getLogger(ControllerCOCollection.class);

    @Autowired
    private ICollectionCOBusiness collectionCOBusiness;

    @Autowired
    private IUtilsMessages utilsMessages;

    @RequestMapping(path = "/desaplicar-pago", method = RequestMethod.POST)
    public Integer bfnDesAplicarPago(@RequestBody CollectionsCODTO dto) {
        try {
            if (dto.getCodIntroCartera() == null) {
                throw new UnprocessableEntity(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codIntroCartera"));
            }
            return collectionCOBusiness.bfnDesAplicarPago(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/refinanciar-deuda", method = RequestMethod.POST)
    public Double refinanciarDeuda(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.refinanciarDeuda(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/pagar-deuda", method = RequestMethod.POST)
    public Integer vfnPagos(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.vfnPagos(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/ingreso-a-cuenta", method = RequestMethod.POST)
    public Long ingresoACuenta(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.ingresoACuenta(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/amortizar", method = RequestMethod.POST)
    public Double amortizar(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.amortizar(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
