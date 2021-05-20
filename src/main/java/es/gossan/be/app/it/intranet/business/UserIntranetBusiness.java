package es.gossan.be.app.it.intranet.business;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.intranet.connector.GossanIntranetConnector;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@Component("userIntranetBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class UserIntranetBusiness implements IUserIntranetBusiness {

    @Autowired
    private GossanIntranetConnector gossanIntranetConnector;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private IUtilsMessages utilsMessages;

    public void init() {
    }

    @Override
    public Boolean isActive() {
        return gossanIntranetConnector != null && !StringUtils.isBlank(gossanIntranetConnector.urlService());
    }

    @Override
    public void create(UserIntranetDTO user) throws BusinessException, RuleException {
        if (isActive() && !StringUtils.isBlank(user.getUsername())) {
            try {
                UserIntranetDTO userIntranet = null;

                userIntranet = new UserIntranetDTO(user.getUsername());
                userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user");

                restTemplate.exchange(urlServicice.toString(), HttpMethod.POST,
                        new HttpEntity<UserIntranetDTO>(userIntranet, gossanIntranetConnector.header()), Void.class);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage(), e);
            }
        }
    }

    @Override
    public void modify(UserIntranetDTO entity, UserIntranetDTO newUser) throws BusinessException, RuleException {
        if (isActive() && !StringUtils.equals(entity.getUsername(), newUser.getUsername())) {

            if (StringUtils.isNotBlank(entity.getUsername()) && StringUtils.isNotBlank(newUser.getUsername())) {
                // si existe --> mejor buscar en el sistema.
                doUpdate(entity, newUser);
            } else {
                if (StringUtils.isNotBlank(entity.getUsername()) && StringUtils.isBlank(newUser.getUsername())) {
                    delete(newUser);
                } else {
                    if (StringUtils.isNotBlank(newUser.getUsername())) {
                        create(newUser);
                    }
                }
            }
        }
    }

    public void doUpdate(UserIntranetDTO entity, UserIntranetDTO newUser) throws BusinessException, RuleException {
        try {
            UserIntranetDTO userIntranet = null;

            userIntranet = new UserIntranetDTO(newUser.getUsername());
            userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

            StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/")
                    .append(URLEncoder.encode(entity.getUsername(), StandardCharsets.UTF_8.name()));

            restTemplate.exchange(urlServicice.toString(), HttpMethod.PUT,
                    new HttpEntity<UserIntranetDTO>(userIntranet, gossanIntranetConnector.header()), Void.class);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(UserIntranetDTO user) throws BusinessException, RuleException {
        if (isActive() && StringUtils.isNotBlank(user.getUsername())) {
            try {
                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/")
                        .append(URLEncoder.encode(user.getUsername(), StandardCharsets.UTF_8.name()));

                restTemplate.exchange(urlServicice.toString(), HttpMethod.DELETE, new HttpEntity<Object>(gossanIntranetConnector.header()),
                        Void.class);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage(), e);
            }
        }
    }

    public UserIntranetDTO find(UserIntranetDTO user) throws BusinessException, RuleException {
        if (!StringUtils.isBlank(user.getUsername())) {
            try {
                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/")
                        .append(URLEncoder.encode(user.getUsername(), StandardCharsets.UTF_8.name()));

                ResponseEntity<UserIntranetDTO> responseEntity = restTemplate.exchange(urlServicice.toString(), HttpMethod.GET,
                        new HttpEntity<Object>(gossanIntranetConnector.header()), UserIntranetDTO.class);

                if (responseEntity.getBody() != null) {
                    return responseEntity.getBody();
                }

            } catch (Exception e) {
                throw new BusinessException(e.getMessage(), e);
            }
        }
        return null;
    }

    @Override
    public void checkForNew(UserIntranetDTO newUser) throws RuleException, BusinessException {
        if (isActive() && StringUtils.isNoneBlank(newUser.getUsername())) {
            exists(newUser);
        }
    }

    @Override
    public void checkForUpdate(UserIntranetDTO entity, UserIntranetDTO newUser) throws RuleException, BusinessException {
        if (isActive() && !StringUtils.equals(entity.getUsername(), newUser.getUsername()) && !StringUtils.isBlank(newUser.getUsername())) {
            exists(newUser);
        }
    }

    private void exists(UserIntranetDTO newUser) throws BusinessException, RuleException {
        UserIntranetDTO userCustomerArea = find(newUser);
        if (userCustomerArea != null && StringUtils.isNotBlank(userCustomerArea.getUsername()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
    }
}
