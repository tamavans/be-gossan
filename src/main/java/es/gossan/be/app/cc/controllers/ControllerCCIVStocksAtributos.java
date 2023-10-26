package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVStocksAtributosCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.api.cc.almacen.IVStocksAtributosUpdateCodAbonadoDTO;
import es.gossan.common.dto.api.cc.almacen.IVStocksAtributosUpdateTxtAtributoDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS)
public class ControllerCCIVStocksAtributos {

    private static Logger logger = Logger.getLogger(ControllerCCIVStocksAtributos.class);

    @Autowired
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<IVStocksAtributosCCDTO> obtenerTodos() {

        List<IVStocksAtributosCCDTO> list = null;
        try {
            list = ivStocksAtributosCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<IVStocksAtributosCCDTO> search(@RequestBody IVStocksAtributosCCDTO dto) {
        try {
            return ivStocksAtributosCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/{almacen}/{articulo}/{codSec}", method = RequestMethod.PATCH)
    public List<IVStocksAtributosCCDTO> updateCodAbonado(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec,
            @RequestBody IVStocksAtributosUpdateCodAbonadoDTO codAbonadoDTO) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(almacen, articulo));
            filtro.setCodSeq(codSec);
            return ivStocksAtributosCCBusiness.updateCodAbonado(filtro, codAbonadoDTO.getCodAbonado());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/{almacen}/{articulo}/{codSec}/{codAtributo}", method = RequestMethod.PATCH)
    public IVStocksAtributosCCDTO updateTxtAtributo(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec,
            @PathVariable Long codAtributo, @RequestBody IVStocksAtributosUpdateTxtAtributoDTO txtAtributoDTO) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(almacen, articulo));
            filtro.setCodSeq(codSec);
            filtro.setCodAtributo(codAtributo);
            return ivStocksAtributosCCBusiness.updateTxtAtributo(filtro, txtAtributoDTO.getTxtAtributo());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/{almacen}/{articulo}/{codSec}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec) {
        try {
            IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
            dto.setStock(new IVStocksCCDTO(almacen, articulo));
            dto.setCodSeq(codSec);
            ivStocksAtributosCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/modifyAll", method = RequestMethod.PUT)
    public void updateAll(@RequestBody List<IVStocksAtributosCCDTO> list) {

        try {
            ivStocksAtributosCCBusiness.modifyAll(list);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findByArticulo/{codArticulo}", method = RequestMethod.GET)
    public List<IVStocksAtributosCCDTO> findByArticulo(@PathVariable Long codArticulo) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            return ivStocksAtributosCCBusiness.findByArticulo(filtro);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerTelefonos/{codArticulo}", method = RequestMethod.GET)
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(@PathVariable Long codArticulo) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            return ivStocksAtributosCCBusiness.obtenerTelefonos(filtro);
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerTelefonos/{codArticulo}/{codAbonado}", method = RequestMethod.GET)
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(@PathVariable Long codArticulo, @PathVariable Long codAbonado) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            filtro.setCodAbonado(codAbonado);
            return ivStocksAtributosCCBusiness.obtenerTelefonos(filtro);
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
