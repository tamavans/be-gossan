package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.ConceptosBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IConceptosBIBusiness extends IBasicBusiness<ConceptosBIDTO, ConceptosBIMapper> {

    public List<ConceptosBIDTO> getComboConceptos() throws BusinessException, RuleException;

    List<Long> obtenerCtaContables(ConceptosBIDTO dto) throws BusinessException;

    List<ConceptosBIDTO> obtenerConceptosPorTipo(ConceptosBIDTO dto) throws BusinessException;

    void actualizarPorServicio(ConceptosBIDTO dto) throws BusinessException;

    void actualizarProducto(ConceptosBIDTO dto) throws BusinessException;

    boolean enUso(ConceptosBIDTO dto) throws BusinessException;

    Double obtenerImpuesto(ConceptosBIDTO dto, Long catCliente, Long codProvincia) throws BusinessException;
}
