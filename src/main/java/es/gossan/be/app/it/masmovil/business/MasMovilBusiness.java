package es.gossan.be.app.it.masmovil.business;

import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.it.telefonia.masmovil.MMDataAttributes;
import es.gossan.common.dto.app.it.telefonia.masmovil.MasMovilConstantes;
import es.gossan.common.dto.app.it.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.dto.app.pr.TipoAccionProgramada;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("masMovilBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MasMovilBusiness implements IMasMovilBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4274472221782976289L;
    private static final Logger logger = LoggerFactory.getLogger(MasMovilBusiness.class);

    @Autowired
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    @Autowired
    private MasMovilClientServer masMovilClient;

    @Transactional(propagation = Propagation.NEVER)
    public void recuperarAltaNuevas() throws BusinessException, RuleException, ApiException {
        AccionesProgramadasPRDTO taskFilter = new AccionesProgramadasPRDTO();
        taskFilter.setCodProvision(ProvisionEnum.MASMOVIL.getValue());
        taskFilter.setIndAccion(TipoAccionProgramada.POST_ALTA.getValue());
        taskFilter.setFiltrarNoEjecutada(Boolean.TRUE);
        List<AccionesProgramadasPRDTO> listTask = accionesProgramadasPRBusiness.find(taskFilter);
        taskFilter = null;

        if (listTask != null && !listTask.isEmpty()) {
            ObjectMapper omapper = new ObjectMapper();
            Map<String, String> data = null;
            omapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            LineaTelefonicaDTO lineaFiltro = new LineaTelefonicaDTO();
            List<LineaTelefonicaDTO> listLinea = null;
            AbonadosCCDTO abonado = null;
            for (AccionesProgramadasPRDTO task : listTask) {
                try {
                    data = omapper.readValue(task.getTxtRequest(), new TypeReference<Map<String, String>>() {
                    });
                    lineaFiltro.setReferenciaCliente(data.get(MMDataAttributes.REF_CLIENTE.name()));
                    lineaFiltro.setIcc(data.get(MMDataAttributes.ICCID.name()));
                    listLinea = masMovilClient.findLine(lineaFiltro);
                    if (listLinea != null && !listLinea.isEmpty()) {
                        abonado = new AbonadosCCDTO(Long.parseLong(data.get(MMDataAttributes.COD_ABONADO.name())));
                        abonado = abonadosCCBusiness.findById(abonado);
                        abonado.setTxtAlias(abonado.getTxtTerminal());
                        abonado.setTxtTerminal(listLinea.get(0).getTelefono());
                        abonadosCCBusiness.modify(abonado);
                        task.setIndError(0);
                        accionesProgramadasPRBusiness.modify(task);
                    }
                } catch (IOException e) {
                    logger.error(task.getTxtRequest());
                    logger.error(e.getMessage(), e);

                }
            }
        }

    }

    /**
     * Recupera los atributos contrato portabilidad más movil de las portabilidades pendientes (atributo portabilidad pdte).
     * 
     * @throws ApiException
     */
    @Override
    public void procesarPortabilidades() throws BusinessException, RuleException, ApiException {
        logger.info("Recuperadon contratos portabilidades pdtes");
        List<AbonadoAtributoCCDTO> list = abonadoAtributoCCBusiness.obtenerContratosPortabilidadesMasMovil();
        if (list != null && !list.isEmpty()) {
            logger.info("Contratos recuperados " + String.valueOf(list.size()));

            LineaTelefonicaDTO linea = null;
            AbonadosCCDTO abonado = null;
            SimpleDateFormat sdf = new SimpleDateFormat(MasMovilConstantes.Formatos.FECHA_PORTABILIDAD);
            for (AbonadoAtributoCCDTO item : list) {
                if (!StringUtils.isBlank(item.getValue())) {
                    linea = masMovilClient.portabilityDetail(item.getValue());
                    if (MasMovilConstantes.Estados.Fase.S.name().equals(linea.getEstado())) {
                        abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(item.getAbonado().getId()));
                        try {
                            abonado.setFecInstalacion(sdf.parse(linea.getFechaVentanaCambio()));
                            abonadosCCBusiness.modify(abonado);
                            abonadoAtributoCCBusiness
                                    .delete(new AbonadoAtributoCCDTO(abonado.getId(), item.getAtributo().getId(), 1l, "0", new Date()));
                        } catch (ParseException e) {
                            logger.error(e.getMessage(), e);
                        }
                    }
                }

            }
        }
    }
}
