package es.gossan.be.app.ra.llamadas.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.BolsasMinutosRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;

@Component("bolsasMinutosRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BolsasMinutosRABusiness extends AdapterBasicBusiness<BolsasMinutosRADTO, BolsasMinutosRAMapper> implements IBolsasMinutosRABusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -2667253069833636161L;

    @Override
    @Autowired(required = true)
    public void setDao(BolsasMinutosRAMapper bolsasMinutosRADAO) {
        super.setDao(bolsasMinutosRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void afterFind(List<BolsasMinutosRADTO> list, BolsasMinutosRADTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);
        if (list != null && !list.isEmpty()) {
            for (BolsasMinutosRADTO b : list) {
                b.setIndTipo(b.getNumMinutoslibresInicial() != null && b.getNumMinutoslibresInicial().longValue() > 100000 ? 1 : 0);
                // condicion compartida en LlamadasAccion - area cliente.
            }
        }
    }
}