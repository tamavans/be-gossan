package es.gossan.be.security.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.security.business.GossanUserDetailsBusiness;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_USERMANAGER)
public class ControllerUserManager {

    @Autowired
    private GossanUserDetailsBusiness userDetailsService;

    @PostMapping(path = "/user/")
    public void createUser(@RequestBody UserDTO user) {
        try {
            userDetailsService.createUser(user);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/user/")
    public void updateExtendsUser(@RequestBody UserDTO user) {
        try {
            userDetailsService.updateExtendsUser(GosUserDTO.build(user));
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/user/find-user-name/{username}")
    public UserDTO findUserByUserName(@PathVariable String username) {
        GosUserDTO gUser = userDetailsService.findUserByUserName(username);
        if (gUser != null) {
            return gUser.toUserDTO();
        }
        return null;
    }

    @PostMapping(path = "/user/find")
    public List<UserNodeData> findUser(@RequestBody UserNodeData filtro) {
        return userDetailsService.findUser(filtro);
    }

    @GetMapping(path = "/user/find-all")
    public List<UserDTO> findAllUserNames() {
        return userDetailsService.findAllUserNames().stream().map(u -> u.toUserDTO()).collect(Collectors.toList());
    }

    @DeleteMapping(path = "/user/{username}")
    public void deleteUser(@PathVariable String username) {
        userDetailsService.deleteUser(username);
    }

    /** AUTH | GRUPOS **/
    @PostMapping(path = "/grupo/")
    public void createGroup(@RequestBody GroupDTO groupDTO) {
        userDetailsService.createGroup(groupDTO.getGroup(), new ArrayList<>());
    }

    @GetMapping(path = "/grupo/names")
    public List<String> findAllGroups() {
        return userDetailsService.findAllGroups();
    }

    @GetMapping(path = "/grupo/{grupo}/authorities")
    public List<String> findGroupAuthorities(@PathVariable String grupo) {
        List<String> authList = new ArrayList<>();
        List<GrantedAuthority> grantedAuthList = userDetailsService.findGroupAuthorities(grupo);
        if (grantedAuthList != null && !grantedAuthList.isEmpty())
            for (GrantedAuthority ga : grantedAuthList) {
                authList.add(ga.getAuthority());
            }

        return authList;
    }

    @DeleteMapping(path = "/grupo/{grupo}")
    public void deleteGroup(@PathVariable String grupo) {
        userDetailsService.deleteGroup(grupo);
    }

    @DeleteMapping(path = "/grupo/{grupo}/user/{username}")
    public void removeUserFromGroup(@PathVariable String username, @PathVariable String grupo) throws BusinessException, RuleException {
        userDetailsService.removeUserFromGroup(username, grupo);
    }

    @DeleteMapping(path = "/grupo/{grupo}/auth/{auth}")
    public void removeGroupAuthority(@PathVariable String auth, @PathVariable String grupo) throws BusinessException, RuleException {
        userDetailsService.removeGroupAuthority(grupo, new SimpleGrantedAuthority(auth));

    }

    @PostMapping(path = "/grupo/{grupo}/user/{user}")
    public void addUserToGroup(@PathVariable String user, @PathVariable String grupo) throws BusinessException, RuleException {
        userDetailsService.addUserToGroup(user, grupo);
    }

    @PostMapping(path = "/grupo/{grupo}/auth/{auth}")
    public void addGroupAuthority(@PathVariable String grupo, @PathVariable String auth) throws BusinessException, RuleException {
        userDetailsService.addGroupAuthority(grupo, new SimpleGrantedAuthority(auth));
    }

    @GetMapping(path = "/auth/find-all")
    public List<String> findAllAuthorization() {
        return userDetailsService.findAllAuthorization();
    }

    @PostMapping(path = "/auth/{authority}/{username}")
    public void addAutorization(@PathVariable String username, @PathVariable String authority) {
        userDetailsService.addAutorization(username, authority);
    }

    @DeleteMapping(path = "/auth/{authority}/{username}")
    public void removeUserFromAutorization(@PathVariable String username, @PathVariable String authority) {
        userDetailsService.removeUserFromAutorization(username, authority);
    }

    @GetMapping(path = "/auth/find-all-group-auth")
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return userDetailsService.findAllGroupsWithAuthorization();
    }

    /** DOMINIOS **/
    @PostMapping(path = "/domain/")
    public void crearDominio(@RequestBody DomainDTO domain) {
        userDetailsService.crearDominio(domain);
    }

    @PutMapping(path = "/domain/")
    public void actualizarDominio(@RequestBody DomainDTO domain) {
        userDetailsService.actualizarDominio(domain);
    }

    @DeleteMapping(path = "/domain/{id}")
    public void eliminarDomino(@PathVariable Long id) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        userDetailsService.eliminarDomino(d);
    }

    @GetMapping(path = "/domain/")
    public List<DomainDTO> obtenerDominios() {
        return userDetailsService.obtenerDominios();
    }

    @PostMapping(path = "/domain/usuario")
    public void anadirDominios(@RequestBody UserDTO usuario) {
        userDetailsService.anadirDominios(GosUserDTO.build(usuario));
    }

    @PostMapping(path = "/domain/default/{id}/usuario/{username}")
    public void marcarDominioPorDefecto(@PathVariable Long id, @PathVariable String username) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        userDetailsService.marcarDominioPorDefecto(d, GosUserDTO.build().withUsername(username));
    }

    @DeleteMapping(path = "/domain/{id}/usuario/{username}")
    public void eliminarDominoUsuario(@PathVariable Long id, @PathVariable String username) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        userDetailsService.eliminarDominoUsuario(d, GosUserDTO.build().withUsername(username));
    }

    @GetMapping(path = "/domain/usuario/{username}")
    public List<DomainDTO> dominiosDeUsuario(@PathVariable String username) {
        return userDetailsService.dominiosDeUsuario(GosUserDTO.build().withUsername(username));
    }

}
