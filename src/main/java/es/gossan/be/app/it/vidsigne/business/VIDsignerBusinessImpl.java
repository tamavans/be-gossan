package es.gossan.be.app.it.vidsigne.business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.google.api.client.repackaged.org.apache.commons.codec.binary.Base64;

import es.gossan.be.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.be.app.it.vidsigner.connector.VIDsignerConnector;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.EstadosDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.it.vidsigner.client.api.DevicesApi;
import es.gossan.it.vidsigner.client.api.DocumentsApi;
import es.gossan.it.vidsigner.client.api.SignedDocumentsApi;
import es.gossan.it.vidsigner.client.model.DeviceDTO;
import es.gossan.it.vidsigner.client.model.DocumentDTO;
import es.gossan.it.vidsigner.client.model.DocumentInfoDTO;
import es.gossan.it.vidsigner.client.model.DocumentStatusEnum;
import es.gossan.it.vidsigner.client.model.DocumentsReporLangEnum;

@Component("vIDsignerBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VIDsignerBusinessImpl implements VIDsignerBusiness {

    private static final long serialVersionUID = 8078133493355852772L;

    private static final Logger LOGGER = LogManager.getLogger(VIDsignerBusinessImpl.class);

    private static final String USER_AGENT = "gossan-gosbilling";

    private static final String PRE_EXTERNAL_ID = "VIDsigner_";

    @Autowired
    private VIDsignerConnector vIDsignerConnector;
    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    private DevicesApi devicesApi;
    private DocumentsApi documentsApi;
    private SignedDocumentsApi signedDocumentsApi;

    @PostConstruct
    public void init() {
        try {
            if (vIDsignerConnector != null) {
                devicesApi = new DevicesApi();
                devicesApi.getApiClient().setUserAgent(USER_AGENT);
                devicesApi.getApiClient().setDebugging(true);

                documentsApi = new DocumentsApi();
                documentsApi.getApiClient().setUserAgent(USER_AGENT);
                documentsApi.getApiClient().setDebugging(true);

                signedDocumentsApi = new SignedDocumentsApi();
                signedDocumentsApi.getApiClient().setUserAgent(USER_AGENT);
                signedDocumentsApi.getApiClient().setDebugging(true);
            }
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    private List<DeviceDTO> devicesGet() throws BusinessException {
        List<DeviceDTO> listDevice = new ArrayList<>();

        try {
            if (vIDsignerConnector != null) {
                devicesApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
                devicesApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

                listDevice = devicesApi.devicesGet();
            }

            Collections.sort(listDevice, new Comparator<DeviceDTO>() {

                @Override
                public int compare(DeviceDTO o1, DeviceDTO o2) {

                    if (o1.getDeviceName() == null) {
                        return -1;
                    }

                    if (o2.getDeviceName() == null) {
                        return 1;
                    }

                    return o1.getDeviceName().compareTo(o2.getDeviceName());
                }
            });
        } catch (es.gossan.it.vidsigner.client.ApiException e) {
            if (e.getCode() != 404) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return listDevice;
    }

    /**
     * Devuelve el identificador único global del documento a firmar.
     */
    private String documentsPost(DocumentDTO document) throws BusinessException {
        try {
            if (vIDsignerConnector != null) {
                documentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
                documentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

                return documentsApi.documentsPost(document).getDocGUI();
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return null;
    }

    private void signedDocumentsDelete(String docGUI) throws BusinessException {
        try {
            if (vIDsignerConnector != null) {
                signedDocumentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
                signedDocumentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

                signedDocumentsApi.signedDocumentsDelete(docGUI);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private DocumentDTO signedDocumentsGet(String docGUI) throws BusinessException {
        try {
            if (vIDsignerConnector != null) {
                signedDocumentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
                signedDocumentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

                return signedDocumentsApi.signedDocumentsGet(docGUI);
            }
        } catch (es.gossan.it.vidsigner.client.ApiException e) {
            if (e.getCode() == 404) {
                LOGGER.warn(String.format("DocGUI: %s", docGUI));
                LOGGER.warn(e.getMessage());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return null;
    }

    private DocumentDTO signedDocumentsReportGet(String docGUI, DocumentsReporLangEnum lang) throws BusinessException {
        try {
            if (vIDsignerConnector != null) {
                signedDocumentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
                signedDocumentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

                return signedDocumentsApi.signedDocumentsReportGet(docGUI, lang);
            }
        } catch (es.gossan.it.vidsigner.client.ApiException e) {
            if (e.getCode() == 404) {
                LOGGER.warn(String.format("DocGUI: %s", docGUI));
                LOGGER.warn(e.getMessage());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return null;
    }

    @Override
    public List<ItemDTO<String>> getDevicesList() throws BusinessException {
        List<ItemDTO<String>> listItem = new ArrayList<>();

        List<DeviceDTO> listDevice = devicesGet();

        for (DeviceDTO deviceLoop : listDevice) {
            listItem.add(new ItemDTO<>(deviceLoop.getDeviceName(), deviceLoop.getDeviceDescription()));
        }

        return listItem;
    }

    @Override
    public void bioSign(StreamDTO streamContrato, Long codCliente) {

    }

    @Override
    public void bioSign(StreamDTO streamContrato, Long codCliente, Long codAbonado) {

    }

    @Override
    public void emailAndAmsSign(StreamDTO streamContrato, Long codCliente) {

    }

    @Override
    public void emailAndAmsSign(StreamDTO streamContrato, Long codCliente, Long codAbonado) {

    }

    @Override
    public void notification(DocumentInfoDTO documentInfo, String docGUI) throws BusinessException, RuleException, ApiException {
        if (documentInfo.getDocStatus() == DocumentStatusEnum.SIGNED) {
            updateDocument(docGUI);
        }
    }

    private void updateDocument(String docGUI) throws BusinessException, RuleException, ApiException {
        DocumentDTO document = null;
        DocumentDTO documentsReport = null;
        GestionDocumentalCCDTO gestionDocumental = new GestionDocumentalCCDTO();
        List<GestionDocumentalCCDTO> listGestionDocumental = null;

        gestionDocumental.setExternalId(PRE_EXTERNAL_ID + docGUI);
        gestionDocumental.setIndEstado(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValor());

        listGestionDocumental = gestionDocumentalCCBusiness.find(gestionDocumental);

        if (listGestionDocumental != null && !listGestionDocumental.isEmpty()) {
            document = signedDocumentsGet(docGUI);

            if (StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DOWNLOAD_REPORT))) {
                documentsReport = signedDocumentsReportGet(docGUI, DocumentsReporLangEnum.fromValue(
                        paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DOWNLOAD_REPORT_LANG, DocumentsReporLangEnum.SPANISH.getValue())));
            }

            gestionDocumental = listGestionDocumental.get(0);

            // Establezco el fichero asociado al contrato
            gestionDocumental.setFecFichero(new Date());
            gestionDocumental.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValor());

            if (document != null) {
                gestionDocumental.setBinFichero(Base64.decodeBase64(document.getDocContent()));
            }

            gestionDocumentalCCBusiness.modify(gestionDocumental);

            if (StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DOWNLOAD_REPORT))) {
                // Creo el fichero asociado a la evidencia
                gestionDocumental.setName("Report_" + gestionDocumental.getName());

                if (documentsReport != null) {
                    gestionDocumental.setBinFichero(Base64.decodeBase64(documentsReport.getDocContent()));
                }

                gestionDocumentalCCBusiness.create(gestionDocumental);
            }

            if (StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DELETE_DOCUMENT)) && document != null
                    && (documentsReport != null || StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DOWNLOAD_REPORT)))) {
                signedDocumentsDelete(docGUI);
            }
        }
    }
}
