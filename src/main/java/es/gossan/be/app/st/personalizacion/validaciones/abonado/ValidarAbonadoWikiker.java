package es.gossan.be.app.st.personalizacion.validaciones.abonado;

import java.util.ArrayList;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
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
import es.gossan.common.utils.UtilsEnum;

@Component("validarAbonadoWikiker")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarAbonadoWikiker implements ValidarEntidades<AbonadosCCDTO> {

    public static final long ATR_RADIUS = 1;
    public static final long ATR_PASSWD_RADIUS = 2;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        anadirAtributosRadius(dto);
    }

    /**
     * @param dto
     */
    private void anadirAtributosRadius(AbonadosCCDTO dto) {
        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            boolean encontradoRadius = false;
            boolean encontradoPassRadius = false;
            for (AbonadoAtributoCCDTO item : dto.getAtributos()) {
                if (item.getAtributo() != null && item.getAtributo().getId() != null) {
                    if (item.getAtributo().getId().longValue() == ATR_RADIUS) {
                        encontradoRadius = true;
                        if (StringUtils.isBlank(item.getName())) {
                            item.setName(UtilsEnum.instance.generarCadenaAleatoria(8));
                        }
                    } else {
                        if (item.getAtributo().getId().longValue() == ATR_PASSWD_RADIUS) {
                            encontradoPassRadius = true;
                            if (StringUtils.isBlank(item.getName())) {
                                item.setName(UtilsEnum.instance.generarCadenaAleatoria(10));
                            }
                        }
                    }
                }

                if (encontradoPassRadius && encontradoRadius) {
                    break;
                }
            }

            if (!encontradoRadius) {
                crearAtributoAleatorio(dto, ATR_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(8));
            }
            if (!encontradoPassRadius) {
                crearAtributoAleatorio(dto, ATR_PASSWD_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(10));
            }
        } else {
            crearAtributoAleatorio(dto, ATR_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(8));
            crearAtributoAleatorio(dto, ATR_PASSWD_RADIUS, UtilsEnum.instance.generarCadenaAleatoria(10));
        }
    }

    /**
     * @param dto
     */
    private void crearAtributoAleatorio(AbonadosCCDTO dto, long idAtributo, String valor) {
        AbonadoAtributoCCDTO atributos = null;
        if (dto.getAtributos() == null) {
            dto.setAtributos(new ArrayList<AbonadoAtributoCCDTO>());
        }
        atributos = new AbonadoAtributoCCDTO();
        atributos.setAbonado(dto);
        atributos.setFecValor(new Date());
        atributos.setAtributo(new AtributosDTO(idAtributo, null));
        atributos.setName(valor);
        dto.getAtributos().add(atributos);
    }

}
