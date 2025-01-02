package es.gossan.be.app.re.informes.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.re.informes.ContratoREDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.re.informes.business.IContratoREBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_CONTRATOS)
public class ControllerREContratos {

    private static final Logger logger = LoggerFactory.getLogger(ControllerREContratos.class);

    @Autowired
    private IContratoREBusiness contratoREBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @PostMapping(path = "/")
    public StreamDTO imprimeContrato(@RequestBody ContratoREDTO dto) {
        try {
            return contratoREBusiness.imprimeContrato(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
