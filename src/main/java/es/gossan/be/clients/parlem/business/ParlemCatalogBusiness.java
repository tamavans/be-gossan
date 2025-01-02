package es.gossan.be.clients.parlem.business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.clients.parlem.dto.catalog.CatalogDTO;
import es.gossan.be.clients.parlem.dto.controller.CatalogConfigResponseDTO;
import es.gossan.kernel.clients.parlem.business.IParlemCatalogPRBusiness;
import es.gossan.kernel.clients.parlem.dto.ParlemCatalogPRDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.UtilsEnum;

@Component("parlemCatalogBusiness")
@RequestScope
public class ParlemCatalogBusiness implements IParlemCatalogBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -792519197798255860L;

    private static final String PARLEM_API_KEY = "x-ParlemApiKey";

    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private IParlemCatalogPRBusiness parlemCatalogPRBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IParlemCatalogSincronizeBusiness parlemCatalogSincronizeBusiness;

    @Override
    public void sincronizar() throws BusinessException {
        List<ParlemCatalogPRDTO> listParlemCatalog = consultarCatalogo();

        for (ParlemCatalogPRDTO parlemCatalogLoop : listParlemCatalog) {
            parlemCatalogSincronizeBusiness.sincronize(parlemCatalogLoop);
        }
    }

    @Override
    public CatalogConfigResponseDTO configuracion(String pimBusinessKey) throws BusinessException, RuleException, ApiException {
        CatalogConfigResponseDTO catalogConfigResponse = null;

        ParlemCatalogPRDTO parlemCatalog = new ParlemCatalogPRDTO();
        parlemCatalog.setDisplayPimBusinessKey(pimBusinessKey);

        List<ParlemCatalogPRDTO> listParlemCatalog = parlemCatalogPRBusiness.find(parlemCatalog);

        if (listParlemCatalog != null && !listParlemCatalog.isEmpty()) {
            catalogConfigResponse = new CatalogConfigResponseDTO();

            catalogConfigResponse.setCodPaquete(listParlemCatalog.get(0).getCodPaquete());
            catalogConfigResponse.setCodServicioPromocion(listParlemCatalog.get(0).getCodServicioPromocion());
            catalogConfigResponse.setCodPenalizacion(listParlemCatalog.get(0).getCodPenalizacion());
        }

        return catalogConfigResponse;
    }

    private List<ParlemCatalogPRDTO> consultarCatalogo() throws BusinessException {
        String apiUrl;
        String apiKey;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_CATALOGO_API_URL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            apiUrl = param.getValor();
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Falta parámetro " + FinalParamGSEnum.PARLEM_CATALOGO_API_URL.name());
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_CATALOGO_API_KEY);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            apiKey = param.getValor();
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Falta parámetro " + FinalParamGSEnum.PARLEM_CATALOGO_API_KEY.name());
        }

        List<ParlemCatalogPRDTO> list = new ArrayList<>();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set(PARLEM_API_KEY, apiKey);

        ResponseEntity<List<CatalogDTO>> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.GET, new HttpEntity<Object>(headers),
                new ParameterizedTypeReference<List<CatalogDTO>>() {
                });

        if (responseEntity.getBody() != null) {
            ParlemCatalogPRDTO parlemCatalog;
            for (CatalogDTO catalogLoop : responseEntity.getBody()) {
                parlemCatalog = new ParlemCatalogPRDTO();

                parlemCatalog.setCatalogId(catalogLoop.getId());
                parlemCatalog.setDiscountsNumber(catalogLoop.getDiscounts().getNumber());
                parlemCatalog.setDiscountsPercentaje(catalogLoop.getDiscounts().getPercentage());
                parlemCatalog.setDisplayName(catalogLoop.getDisplay().getName());
                parlemCatalog.setDisplayPimBusinessKey(catalogLoop.getDisplay().getPimBusinessKey());
                parlemCatalog.setFinalPricePriceWithoutVatFinal(
                        catalogLoop.getFinalPrice().getPriceWithoutVATFinal() == null ? 0 : catalogLoop.getFinalPrice().getPriceWithoutVATFinal());
                parlemCatalog.setPackPimBusinessCode(catalogLoop.getPack().getPimBusinessCode());
                parlemCatalog.setSpecificationsPermanence(catalogLoop.getSpecifications().getPermanence());
                parlemCatalog.setSpecificationsPermanenceTime(catalogLoop.getSpecifications().getPermanenceTime());
                parlemCatalog.setTimeWindowEndDate(UtilsEnum.instance.limpiarFecha(catalogLoop.getTimeWindow().getEndDate()));
                parlemCatalog.setTimeWindowStartDate(UtilsEnum.instance.limpiarFecha(catalogLoop.getTimeWindow().getStartDate()));
                parlemCatalog.setOfferPriceDurationDaysPromotionalPrize(catalogLoop.getOfferPrice().getDurationDaysPromotionalPrize());
                parlemCatalog
                        .setOfferPricePromotionalDurationCalculationMethod(catalogLoop.getOfferPrice().getPromotionalDurationCalculationMethod());
                parlemCatalog.setOfferPricePromotionalPrizeEndDate(
                        UtilsEnum.instance.limpiarFecha(catalogLoop.getOfferPrice().getPromotionalPrizeEndDate()));

                list.add(parlemCatalog);
            }
        }

        return list;
    }

}
