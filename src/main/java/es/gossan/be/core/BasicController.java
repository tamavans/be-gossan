package es.gossan.be.core;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.core.BasicDTO;

public abstract class BasicController<DTO extends BasicDTO, DAO extends BaseMapperInterface<DTO>, BUSINESS extends IBasicBusiness<DTO, DAO>> {

    private BUSINESS business;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<DTO> obtenerTodos() {

        List<DTO> list = null;
        try {
            list = business.findAll(null);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public DTO obtenerPorID(@PathVariable Long id) {
        try {
            return business.findById(getObjectFor(id));
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<DTO> search(@RequestBody DTO dto) {
        try {
            return business.find(dto);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public DTO create(@RequestBody DTO newParam) {
        try {
            return business.create(newParam);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public DTO update(@RequestBody DTO modifyParam) {

        try {
            return business.modify(modifyParam);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        try {
            business.delete(getObjectFor(id));
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    protected void setBusiness(BUSINESS business) {
        this.business = business;
    }

    protected BUSINESS getBusiness() {
        return this.business;
    }

    protected abstract DTO getObjectFor(Long id);

    protected abstract Logger getLogger();
}
