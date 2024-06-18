package es.gossan.be.system.communication.mail.business;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

public interface IConfigMailBusiness {
    ConfigMailDTO ofGsParam() throws BusinessException;

    /**
     * Devuelve la configuración del cliente de correo electrónica atendiendo a la configuración de la empresa o categoría del cliente Gossan.
     * 
     * @param cliente
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>id</li>
     *            <li>[numSerie.id]</li>
     *            </ul>
     * 
     * @return Configuración a aplicar en el cliente de correo electrónico o Null si no existe configuración específica para el cliente Gossan.
     */
    ConfigMailDTO ofCliente(ClienteCCDTO cliente) throws BusinessException;
}
