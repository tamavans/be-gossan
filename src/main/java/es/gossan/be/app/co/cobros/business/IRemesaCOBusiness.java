package es.gossan.be.app.co.cobros.business;

import java.sql.SQLException;

import es.gossan.be.app.co.cobros.mapper.RemesaCOMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IRemesaCOBusiness extends IBasicBusiness<RemesaCODTO, RemesaCOMapper> {

    void updateRemesaTratada(RemesaCODTO remesa) throws SQLException, BusinessException;
}