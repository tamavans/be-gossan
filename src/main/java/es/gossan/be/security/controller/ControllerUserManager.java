package es.gossan.be.security.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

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

    @RequestMapping(path = "/user/", method = RequestMethod.POST)
    public void createUser(@RequestBody UserDTO user) {
        try {
            userDetailsService.createUser(user);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/user/", method = RequestMethod.PUT)
    public void updateExtendsUser(@RequestBody UserDTO user) {
        userDetailsService.updateExtendsUser(GosUserDTO.build(user));
    }

    @RequestMapping(path = "/user/find-user-name/{username}", method = RequestMethod.GET)
    public UserDTO findUserByUserName(@PathVariable String username) {
        GosUserDTO gUser = userDetailsService.findUserByUserName(username);
        if (gUser != null) {
            return gUser.toUserDTO();
        }
        return null;
    }

    @RequestMapping(path = "/user/find", method = RequestMethod.POST)
    public List<UserNodeData> findUser(@RequestBody UserNodeData filtro) {
        return userDetailsService.findUser(filtro);
    }

    @RequestMapping(path = "/user/find-all", method = RequestMethod.GET)
    public List<UserDTO> findAllUserNames() {
        return userDetailsService.findAllUserNames().stream().map(u -> u.toUserDTO()).collect(Collectors.toList());
    }

    @RequestMapping(path = "/user/{username}", method = RequestMethod.DELETE)
    public void deleteUser(@PathVariable String username) {
        userDetailsService.deleteUser(username);
    }

    /** AUTH | GRUPOS **/
    @RequestMapping(path = "/grupo/", method = RequestMethod.POST)
    public void createGroup(@RequestBody GroupDTO groupDTO) {
        userDetailsService.createGroup(groupDTO.getGroup(), new ArrayList<>());
    }

    @RequestMapping(path = "/grupo/names", method = RequestMethod.GET)
    public List<String> findAllGroups() {
        return userDetailsService.findAllGroups();
    }

    @RequestMapping(path = "/grupo/{grupo}/authorities", method = RequestMethod.GET)
    public List<String> findGroupAuthorities(@PathVariable String grupo) {
        List<String> authList = new ArrayList<>();
        List<GrantedAuthority> grantedAuthList = userDetailsService.findGroupAuthorities(grupo);
        if (grantedAuthList != null && !grantedAuthList.isEmpty())
            for (GrantedAuthority ga : grantedAuthList) {
                authList.add(ga.getAuthority());
            }

        return authList;
    }

    @RequestMapping(path = "/grupo/{grupo}", method = RequestMethod.DELETE)
    public void deleteGroup(@PathVariable String grupo) {
        userDetailsService.deleteGroup(grupo);
    }

    @RequestMapping(path = "/grupo/{grupo}/user/{username}", method = RequestMethod.DELETE)
    public void removeUserFromGroup(@PathVariable String username, @PathVariable String grupo) throws BusinessException, RuleException {
        userDetailsService.removeUserFromGroup(username, grupo);

    }

    @RequestMapping(path = "/grupo/{grupo}/auth/{auth}", method = RequestMethod.DELETE)
    public void removeGroupAuthority(@PathVariable String auth, @PathVariable String grupo) throws BusinessException, RuleException {
        userDetailsService.removeGroupAuthority(grupo, new SimpleGrantedAuthority(auth));

    }

    @RequestMapping(path = "/grupo/{grupo}/user/{user}", method = RequestMethod.POST)
    public void addUserToGroup(@PathVariable String user, @PathVariable String grupo) throws BusinessException, RuleException {
        userDetailsService.addUserToGroup(user, grupo);
    }

    @RequestMapping(path = "/grupo/{grupo}/auth/{auth}", method = RequestMethod.POST)
    public void addGroupAuthority(@PathVariable String grupo, @PathVariable String auth) throws BusinessException, RuleException {
        userDetailsService.addGroupAuthority(grupo, new SimpleGrantedAuthority(auth));
    }

    @RequestMapping(path = "/auth/find-all", method = RequestMethod.GET)
    public List<String> findAllAuthorization() {
        return userDetailsService.findAllAuthorization();
    }

    @RequestMapping(path = "/auth/{authority}/{username}", method = RequestMethod.POST)
    public void addAutorization(@PathVariable String username, @PathVariable String authority) {
        userDetailsService.addAutorization(username, authority);
    }

    @RequestMapping(path = "/auth/{authority}/{username}", method = RequestMethod.DELETE)
    public void removeUserFromAutorization(@PathVariable String username, @PathVariable String authority) {
        userDetailsService.removeUserFromAutorization(username, authority);
    }

    @RequestMapping(path = "/auth/find-all-group-auth", method = RequestMethod.GET)
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return userDetailsService.findAllGroupsWithAuthorization();
    }

    /** DOMINIOS **/
    @RequestMapping(path = "/domain/", method = RequestMethod.POST)
    public void crearDominio(@RequestBody DomainDTO domain) {
        userDetailsService.crearDominio(domain);
    }

    @RequestMapping(path = "/domain/", method = RequestMethod.PUT)
    public void actualizarDominio(@RequestBody DomainDTO domain) {
        userDetailsService.actualizarDominio(domain);
    }

    @RequestMapping(path = "/domain/{id}", method = RequestMethod.DELETE)
    public void eliminarDomino(@PathVariable Long id) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        userDetailsService.eliminarDomino(d);
    }

    @RequestMapping(path = "/domain/", method = RequestMethod.GET)
    public List<DomainDTO> obtenerDominios() {
        return userDetailsService.obtenerDominios();
    }

    @RequestMapping(path = "/domain/usuario", method = RequestMethod.POST)
    public void anadirDominios(@RequestBody UserDTO usuario) {
        userDetailsService.anadirDominios(GosUserDTO.build(usuario));
    }

    @RequestMapping(path = "/domain/default/{id}/usuario/{username}", method = RequestMethod.POST)
    public void marcarDominioPorDefecto(@PathVariable Long id, @PathVariable String username) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        userDetailsService.marcarDominioPorDefecto(d, GosUserDTO.build().withUsername(username));
    }

    @RequestMapping(path = "/domain/{id}/usuario/{username}", method = RequestMethod.DELETE)
    public void eliminarDominoUsuario(@PathVariable Long id, @PathVariable String username) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        userDetailsService.eliminarDominoUsuario(d, GosUserDTO.build().withUsername(username));
    }

    @RequestMapping(path = "/domain/usuario/{username}", method = RequestMethod.GET)
    public List<DomainDTO> dominiosDeUsuario(@PathVariable String username) {
        return userDetailsService.dominiosDeUsuario(GosUserDTO.build().withUsername(username));
    }

}
