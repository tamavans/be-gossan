package es.gossan.be.app.it.krill.business;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.it.krillws.AddressProfileDTO;
import es.gossan.common.dto.app.it.krillws.CPEModelDTO;
import es.gossan.common.dto.app.it.krillws.CPEProfileDTO;
import es.gossan.common.dto.app.it.krillws.ContextDTO;
import es.gossan.common.dto.app.it.krillws.CustomerDTO;
import es.gossan.common.dto.app.it.krillws.KrillCPEDTO;
import es.gossan.common.dto.app.it.krillws.KrillCustomerDTO;
import es.gossan.common.dto.app.it.krillws.LineaProfileDTO;
import es.gossan.common.dto.app.it.krillws.PBXDTO;
import es.gossan.common.dto.app.it.krillws.TVProfileDTO;
import es.gossan.common.dto.core.ResponseDTO;

public interface IRESTKrillBusiness {
    // @RequestMapping(value = "/customer", method = RequestMethod.POST)
    // @ResponseStatus(HttpStatus.OK)
    ResponseDTO<CustomerDTO> createCustomer(CustomerDTO dto);

    // @RequestMapping(value = "/customer/{idExterno}", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCustomerDTO readCustomer(String idExterno) throws BusinessException;

    // @RequestMapping(value = "/customer/{idExterno}/full", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCustomerDTO readCustomerFull(String idExterno) throws BusinessException;

    // @RequestMapping(value = "/customer", method = RequestMethod.PUT)
    // @ResponseStatus(HttpStatus.OK)
    ResponseDTO<CustomerDTO> updateCustomer(CustomerDTO dto) throws BusinessException;

    // @RequestMapping(value = "/customer/{idCustomer}", method = RequestMethod.DELETE)
    // @ResponseStatus(HttpStatus.OK)
    ResponseDTO<CustomerDTO> deleteCustomer(String idCustomer) throws BusinessException;

    // @RequestMapping(value = "/cpe", method = RequestMethod.POST)
    // @ResponseStatus(HttpStatus.OK)
    ResponseDTO<CustomerDTO> createCPE(KrillCPEDTO dto) throws BusinessException;

    // @RequestMapping(value = "/cpe/{idCPE}", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCPEDTO readCPE(@PathVariable String idCPE) throws BusinessException;

    // @RequestMapping(value = "/cpe/mac/{referencia}", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCPEDTO readCPERef(String referencia) throws BusinessException;

    // @RequestMapping(value = "/cpe", method = RequestMethod.PUT)
    // @ResponseStatus(HttpStatus.OK)
    ResponseDTO<CustomerDTO> updateCPE(KrillCPEDTO dto) throws BusinessException;

    // @RequestMapping(value = "/cpe/{idCPE}", method = RequestMethod.DELETE)
    // @ResponseStatus(HttpStatus.OK)
    ResponseDTO<CustomerDTO> deleteCPE(String idCPE) throws BusinessException;

    // @RequestMapping(value = "/cpe_models", method = RequestMethod.GET)
    List<CPEModelDTO> readCPEModels() throws BusinessException;

    // @RequestMapping(value = "/cpe_profile", method = RequestMethod.GET)
    List<CPEProfileDTO> readCPEProfile(String tech) throws BusinessException;

    // @RequestMapping(value = "/contexts", method = RequestMethod.GET)
    List<ContextDTO> readContexts() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<PBXDTO> readPBXs() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<TVProfileDTO> readTVProfiles() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<LineaProfileDTO> readLineaProfiles() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<AddressProfileDTO> readAddressProfile() throws BusinessException;
}
