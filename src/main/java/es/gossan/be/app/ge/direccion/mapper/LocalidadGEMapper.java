package es.gossan.be.app.ge.direccion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio Town.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface LocalidadGEMapper extends BaseMapperInterface<LocalidadGEDTO> {
    /**
     * devuelve un listado con los coincidentes.
     * 
     * @param criteria
     * @return listado de registros que coinciden con los criterios
     * @throws GossanMapperException
     */
    List<LocalidadGEDTO> exists(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Busca si existe el código postal en el sistema.
     * 
     * @param criteria
     *            criterios, informar el código postal.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     */
    Integer existsPostalCode(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    /***
     * Obtiene el codigo y el nombre de la localidad. Minima información para mostrar los combos en pantalla.
     * 
     * @param localidad
     *            usa para filtrar el parametro name.
     * @return listado de localidades que cumplen con el filtro.
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO localidad) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integrida 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    // Elimina los códigos postales asociados a la localidad
    void deleteCodigoPostal(LocalidadGEDTO localidad) throws GossanMapperException, SQLException;
}
