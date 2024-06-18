package es.gossan.be.app.st.personalizacion.validaciones.abonado;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;

@Component("validarAbonadoParlem")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarAbonadoParlem implements ValidarEntidades<AbonadosCCDTO> {

    private final Long ATR_FECHA_PARLEM = 8l;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        anadirAtributosFecha(dto);
    }

    /**
     * @param dto
     */
    private void anadirAtributosFecha(AbonadosCCDTO dto) {

        if (dto.getFecInstalacion() != null) {
            if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
                boolean encontrado = false;
                for (AbonadoAtributoCCDTO item : dto.getAtributos()) {
                    if (item.getAtributo() != null && item.getAtributo().getId() != null) {
                        if (item.getAtributo().getId().longValue() == ATR_FECHA_PARLEM) {
                            encontrado = true;
                        }
                    }
                }

                if (!encontrado)
                    crearAtributoFecha(dto);

            } else {
                crearAtributoFecha(dto);
            }
        }
    }

    /**
     * @param dto
     */
    private void crearAtributoFecha(AbonadosCCDTO dto) {
        AbonadoAtributoCCDTO atributos = null;
        if (dto.getAtributos() == null) {
            dto.setAtributos(new ArrayList<AbonadoAtributoCCDTO>());
        }
        atributos = new AbonadoAtributoCCDTO();
        atributos.setAbonado(dto);
        atributos.setFecValor(new Date());
        atributos.setAtributo(new AtributosDTO(ATR_FECHA_PARLEM, null));

        atributos.setName(DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .format((dto.getFecInstalacion().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().minusDays(5))));
        dto.getAtributos().add(atributos);
    }

}
