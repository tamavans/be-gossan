package es.gossan.be.core;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.utils.UtilsEnum;

/**
 * 
 * Contiene las operaciones de negocio comunes a toda la aplicación.
 * 
 * @author jmsanchezmartagon
 * 
 */
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public abstract class BasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> implements IBasicBusiness<E, DAO>, Serializable {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -7225098987150947294L;
    /**
     * interfaz de acceso a datos.
     */
    private DAO dao;

    /**
     * {@inheritDoc}
     */
    @Override
    public E create(E dto) throws BusinessException, RuleException, ApiException {
        E create = null;

        try {
            securityCreate(dto);
            beforeCreate(dto);
            try {
                create = doCreate(dto);
            } catch (BusinessInternalException e) {
                errOracle(e);

                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(dto), e));
            }
            afterCreate(dto, create);

        } catch (ApiException | BusinessException | RuleException e) { // Si se produce una excepción hay que borrar el id asignado.
            if (dto != null)
                dto.setId(null);
            throw e;
        }

        return create;
    }

    /**
     * {@inheritDoc}
     * 
     * @throws ApiException
     */
    @Override
    public void delete(E dto) throws BusinessException, RuleException, ApiException {
        securityDelete(dto);
        beforeDelete(dto);
        try {
            doDelete(dto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }
        afterDelete(dto);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public E modify(E dto) throws BusinessException, RuleException, ApiException {
        E modify = null;

        securityModify(dto);
        beforeModify(dto);
        try {
            modify = doModify(dto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }
        afterModify(dto);

        return modify;
    }

    /**
     * {@inheritDoc}
     * 
     * @throws ApiException
     */
    @Override
    public E findById(E dto) throws BusinessException, RuleException, ApiException {
        E find = null;

        beforeFindById(dto);
        try {
            find = doFindById(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        // hasta q no lo busque no puedo saber si tengo acceso o no.
        // TODO: duplicar al security en before y after
        securityFindId(find);
        afterFindById(find);

        return find;
    }

    /**
     * {@inheritDoc}
     * 
     * @throws ApiException
     */
    @Override
    public List<E> findAll(E dto) throws BusinessException, RuleException, ApiException {
        List<E> find = null;

        securityFindAll(dto);
        beforeFindAll(dto);
        try {
            find = doFindAll();
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        afterFindAll(find);

        return find;
    }

    /**
     * {@inheritDoc}
     * 
     * @throws ApiException
     */
    @Override
    public List<E> find(E dto) throws BusinessException, RuleException, ApiException {
        List<E> find = null;

        securityFind(dto);
        dto = beforeFind(dto);
        try {
            // long item = System.currentTimeMillis();
            // System.out.println("time: " + item
            // + " lanzando query >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>><<");
            find = doFind(dto);
            // long item2 = System.currentTimeMillis();
            // System.out.println("Tiempo total: " + (item2 - item) + "ms");
            // System.out.println("Tiempo total: " + ((item2 - item) / 1000) + "sg");

        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        afterFind(find, dto);

        return find;
    }

    /**
     * Realiza la insercion en bbdd.
     * 
     * @param dto
     *            objeto de dominio.
     * @return devuelve el objeto insertado.
     * @throws BusinessException
     */
    protected E doCreate(E dto) throws BusinessInternalException {
        try {
            this.dao.save(dto);
        } catch (GossanMapperException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        } catch (MyBatisSystemException pe) {
            throw new BusinessInternalException(pe.getMessage(), pe);
        } catch (DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        }
        return dto;
    }

    /**
     * Elimina el objeto de bbdd.
     * 
     * @param dto
     *            objeto de dominio.
     * @throws BusinessException
     */
    protected void doDelete(E dto) throws BusinessInternalException {
        try {
            this.dao.delete(dto);
        } catch (Exception ex) {
            throw new BusinessInternalException(ex.getMessage(), ex);
        }
    }

    /**
     * modificar el objeto en bbdd.
     * 
     * @param dto
     *            objeto de dominio.
     * @return
     * @throws BusinessException
     */
    protected E doModify(E dto) throws BusinessInternalException {
        try {
            this.dao.update(dto);
        } catch (GossanMapperException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        } catch (MyBatisSystemException pe) {
            throw new BusinessInternalException(pe.getMessage(), pe);
        } catch (DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        }
        return dto;
    }

    /**
     * busca el objeto de dominio por id.
     * 
     * @param dto
     *            objeto de dominio.
     * @return objeto.
     * @throws BusinessException
     * @throws RuleException
     */
    protected E doFindById(E dto) throws BusinessInternalException {
        try {
            return this.dao.getById(dto);
        } catch (GossanMapperException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        } catch (MyBatisSystemException pe) {
            throw new BusinessInternalException(pe.getMessage(), pe);
        } catch (DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        }
    }

    /**
     * busca todos los objetos del dominio.
     * 
     * @return listado de elementos.
     * @throws BusinessException
     * @throws RuleException
     */
    protected List<E> doFindAll() throws BusinessInternalException {
        List<E> find = null;
        try {
            find = this.dao.getAll();
        } catch (GossanMapperException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        } catch (MyBatisSystemException pe) {
            throw new BusinessInternalException(pe.getMessage(), pe);
        } catch (DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        }
        return find;
    }

    /**
     * busca todos los objetos del dominio que coinciden con el objeto sample
     * 
     * @return listado de elementos.
     * @throws BusinessException
     * @throws RuleException
     */
    protected List<E> doFind(E criteria) throws BusinessInternalException {
        List<E> find = null;
        try {
            find = this.dao.find(criteria);
        } catch (GossanMapperException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        } catch (MyBatisSystemException pe) {
            throw new BusinessInternalException(pe.getMessage(), pe);
        } catch (DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        }
        return find;
    }

    /**
     * comprueba si el usuario tiene permisos para relizar la operación de alta.
     * 
     * @param dto
     *            objeto de dominio a persistir.
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void securityCreate(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación eliminar.
     * 
     * @param dto
     *            objeto de dominio a eliminar.
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void securityDelete(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación de modificar.
     * 
     * @param dto
     *            objeto de dominio a modificar.
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void securityModify(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación buscar todos.
     * 
     * @param dto
     *            objeto de dominio sobre el que trabajaremos.
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void securityFindAll(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación buscar.
     * 
     * @param dto
     *            objeto de dominio sobre el que trabajaremos.
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void securityFind(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación buscar por id.
     * 
     * @param dto
     *            objeto de dominio.
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void securityFindId(E dto) throws RuleException, BusinessException;

    /**
     * implementa las operaciones a realizar hacer antes de persistir.
     * 
     * @param dto
     *            objeto a persistir
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void beforeCreate(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de persistir.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de eliminar.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void beforeDelete(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de eliminar.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void afterDelete(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de modificar.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void beforeModify(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de modificar.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void afterModify(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de buscar por id.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void beforeFindById(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de buscar por id.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract void afterFindById(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de buscar todos.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void beforeFindAll(E dto) throws RuleException, BusinessException;

    /**
     * implementa las operaciones a realizar hacer despues de buscar todos.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void afterFindAll(List<E> dto) throws RuleException, BusinessException;

    /**
     * implementa las operaciones a realizar hacer antes de buscar.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    protected abstract E beforeFind(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de buscar.
     * 
     * @param dto
     *            objeto de dominio
     * @throws RuleException
     * @throws BusinessException
     */
    protected abstract void afterFind(List<E> list, E dto) throws RuleException, BusinessException;

    /**
     * @return the dao
     */
    public DAO getDao() {
        return dao;
    }

    /**
     * @param dao
     *            the dao to set
     */
    public void setDao(DAO dao) {
        this.dao = dao;
    }

    protected void errOracle(BusinessInternalException e) throws RuleException {
        String messageErrOracle = null;
        String numberErrOracle = null;

        int indexOfFirstORA = StringUtils.indexOfIgnoreCase(e.getMessage(), "ORA-");
        if (indexOfFirstORA >= 0) {
            int indexOfDoublePoint = StringUtils.indexOfIgnoreCase(e.getMessage(), ":", indexOfFirstORA);
            if (indexOfDoublePoint > 0) {

                numberErrOracle = StringUtils.trim(StringUtils.substring(e.getMessage(), indexOfFirstORA + 4, indexOfDoublePoint));

                int indexOfSecondORA = StringUtils.indexOfIgnoreCase(e.getMessage(), "ORA-", indexOfDoublePoint);
                if (indexOfSecondORA >= 0) {
                    messageErrOracle = StringUtils.trim(StringUtils.substring(e.getMessage(), indexOfDoublePoint + 1, indexOfSecondORA));
                } else {
                    messageErrOracle = StringUtils.trim(StringUtils.substring(e.getMessage(), indexOfDoublePoint + 1));
                }
            } else {
                messageErrOracle = e.getMessage();
            }
        }

        if (messageErrOracle != null //
                && numberErrOracle != null //
                && StringUtils.isNumeric(numberErrOracle) //
                && Integer.parseInt(numberErrOracle) > 20000) {
            throw new RuleException(messageErrOracle, new BusinessException(e.getMessage(), e));
        }
    }
}