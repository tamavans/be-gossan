package es.gossan.be.clients.emagina.business;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.alea.felix.rest.FacadeFelix;
import es.gossan.alea.felix.rest.FelixUtilsEnum;
import es.gossan.alea.felix.rest.IFacadeAlea;
import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageTemplateDTO;
import es.gossan.alea.felix.rest.exception.RESTAleaException;
import es.gossan.alea.felix.rest.request.RequestCustomer;
import es.gossan.alea.felix.rest.request.RequestPackage;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.system.communication.mail.business.IMailSender;

public class FinesSemanaEmaginaProcess implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(FinesSemanaEmaginaProcess.class);

    private List<ConfigDevice> list = null;
    private IFacadeAlea facadeAlea;
    private String url;
    private String token;
    private boolean sistemaCompartido;
    private String prefijo;
    private IMailSender mailSender;
    private String mailTo;

    private int kitkat = 0;

    public FinesSemanaEmaginaProcess(String url, String token, boolean sistemaCompartido, String prefijo) {
        list = new LinkedList<>();
        if (sistemaCompartido && StringUtils.isBlank(prefijo)) {
            throw new IllegalArgumentException("FELIX_SHARE NO PROFILE DEF");
        }

        this.url = url;
        this.token = token;
        this.sistemaCompartido = sistemaCompartido;
        this.prefijo = prefijo;

        if (sistemaCompartido && StringUtils.isBlank(prefijo)) {
            throw new IllegalArgumentException("FELIX_SHARE NO PROFILE DEF");
        }
    }

    public FinesSemanaEmaginaProcess mailSender(IMailSender mailSender) {
        this.mailSender = mailSender;
        return this;
    }

    public FinesSemanaEmaginaProcess mailTo(String mailTo) {
        this.mailTo = mailTo;
        return this;
    }

    public FinesSemanaEmaginaProcess add(ConfigDevice device) {
        list.add(device);
        return this;
    }

    @Override
    public void run() {
        List<String> errores = new LinkedList<>();

        if (list != null && !list.isEmpty()) {
            facadeAlea = new FacadeFelix();
            try {
                Map<String, ProductPackageTemplateDTO> templates = facadeAlea.obtenerPackagesTemplate(new RequestPackage(token, url)).stream()
                        .collect(Collectors.toMap(k -> String.valueOf(k.getId()), v -> v));
                // 500-500Mbps-Estabanell_G_QinQ
                String msg = null;
                for (ConfigDevice device : list) {
                    try {
                        if (templates.containsKey(device.getTemplate())) {
                            if (actualizarPlantilla(templates, device) > 0) {
                                msg = "[" + device.toString() + "] Error no se ha encontrado ont para este cliente. ";
                                errores.add(msg);
                                logger.error(msg);
                            }
                        } else {
                            msg = "[" + device.toString() + "] Error la plantilla indicada no existe en felix, por favor revise la configuración. ";
                            errores.add(msg);
                            logger.error(msg);
                        }
                    } catch (RESTAleaException e) {
                        msg = "[" + device.toString() + "] Error de comunicación con Felix. ";
                        errores.add(msg);
                        logger.error(msg);
                        logger.error(e.getMessage(), e);
                    }

                    if (kitkat > 0) {
                        UtilsEnum.instance.sleep(kitkat);
                    }
                }

            } catch (RESTAleaException e) {
                logger.error(e.getMessage(), e);
            }
        }

        if (mailSender != null && !errores.isEmpty()) {

            MailDTO mdto = new MailDTO();

            mdto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(mailTo)));
            mdto.setSubject("Errores Provisión Fines de Semana");
            mdto.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_DISK_ENVIO_MAIL_EMPTY));

            Map<String, Object> params = new HashMap<>();
            StringBuilder sbuild = new StringBuilder();
            errores.stream().forEach(item -> sbuild.append(item).append("<br />"));
            params.put("body", sbuild.toString());

            mdto.setParamsTemplate(params);

            try {
                mailSender.sendMail(mdto);
            } catch (BusinessMailException | ApiMailException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private String getIdExterno(String gossanID) {
        return FelixUtilsEnum.instance.getIdExterno(sistemaCompartido, prefijo, gossanID);
    }

    private int actualizarPlantilla(Map<String, ProductPackageTemplateDTO> templates, ConfigDevice device) throws RESTAleaException {
        RequestCustomer request = new RequestCustomer(token, url);
        request.setCliente(new CustomerDTO());
        request.getCliente().setExternal_id(getIdExterno(String.valueOf(device.getCodCliente())));
        CustomerDTO item = facadeAlea.obtenerClienteExternalID(request);

        int idTemplate = -1;
        if (templates.containsKey(device.getTemplate())) {
            try {
                idTemplate = Integer.parseInt(device.getTemplate());
            } catch (Exception ex) {
                idTemplate = -1;
            }
        }
        if (idTemplate > 0 && item.getProduct_package_groups() != null) {

            ProductPackageGroupDTO ppg = null;
            RequestPackage rpack = new RequestPackage(token, url);

            for (String idt : item.getProduct_package_groups()) {
                rpack.setProductPacakgeGroup(new ProductPackageGroupDTO());
                rpack.getProductPacakgeGroup().setId(idt);
                ppg = facadeAlea.obtenerPackagesGroup(rpack);
                if (ppg != null && ppg.getProduct_packages() != null) {

                    Optional<ProductPackageDTO> product = ppg.getProduct_packages().stream()
                            .filter(p -> StringUtils.equalsIgnoreCase(p.getSerial_number(), device.getSerinalNumber())).findFirst();
                    if (product.isPresent()) {

                        if (product.get().getTemplate().getId() != idTemplate) { // si ya tiene este paquete avanzamos
                            product.get().setTemplate(templates.get(device.getTemplate()));

                            rpack.setProductPacakgeGroup(new ProductPackageGroupDTO());
                            rpack.getProductPacakgeGroup().setId(idt);
                            rpack.setPpGroupUpdate(FelixUtilsEnum.instance.toPPGUpdate(ppg));
                            rpack.getPpGroupUpdate().setActive(Boolean.TRUE);

                            facadeAlea.actualizarProductPackageGroup(rpack);
                        }
                        return 0; // ya hemos encontrado la ont, salimos
                    }
                }

            }
        }

        return 1;
    }

}

class ConfigDevice {

    private Long codCliente;
    private Long codAbonado;
    private String serinalNumber;
    private String template;

    public ConfigDevice(Long codCliente, Long codAbonado, String serinalNumber, String template) {
        super();
        this.codCliente = codCliente;
        this.codAbonado = codAbonado;
        this.serinalNumber = serinalNumber;
        this.template = template;
    }

    @Override
    public String toString() {
        return new StringBuilder().append("cl:").append(codCliente).append(", ab:").append(codAbonado).append(", sn:").append(serinalNumber)
                .append(", tt:").append(template).toString();

    }

    public Long getCodCliente() {
        return codCliente;
    }

    public Long getCodAbonado() {
        return codAbonado;
    }

    public String getSerinalNumber() {
        return serinalNumber;
    }

    public String getTemplate() {
        return template;
    }

}
