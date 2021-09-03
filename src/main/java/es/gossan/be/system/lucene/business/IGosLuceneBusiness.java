package es.gossan.be.system.lucene.business;

import java.util.List;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;

public interface IGosLuceneBusiness {

    /**
     * realiza la indexación de todos los indices de la aplicación. Crea un indice por esquema.
     */
    void indexar() throws BusinessException;

    /**
     * busca un item en un indice determinado a partir del usuario logado .
     * 
     * @param query
     * @return listado de resultados.
     */
    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query) throws RuleException, BusinessException;

    /**
     * busca un item en un indice determinado a partir del usuario logado .
     * 
     * @param query
     * @return listado de resultados.
     */
    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query, String[] fields) throws RuleException, BusinessException;

    /**
     * Indexa un nuevo cliente.
     * 
     * @param cliente
     */
    void indexarCliente(ClienteCCDTO cliente);

    /***
     * Elimina el documento del cliente y lo crea de nuevo.
     * 
     * @param cliente
     */
    void indexarClienteModificado(ClienteCCDTO cliente);

    void eliminarCliente(long codCliente);
}
