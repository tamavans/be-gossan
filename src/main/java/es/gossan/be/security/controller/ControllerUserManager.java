package es.gossan.be.security.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataIntegrityViolationException;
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

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.security.business.GossanUserOracleDetailsManagerImpl;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.be.security.dto.GosUserControllerDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_USERMANAGER)
public class ControllerUserManager {

    @Autowired
    private GossanUserOracleDetailsManagerImpl gossanUserDetailsManager;

    @PostMapping(path = "/user/")
    public void createUser(@RequestBody GosUserControllerDTO user) {
        try {
            gossanUserDetailsManager.createUser(user.toGosUserDTO());
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof RuleException re) {
                throw new UnprocessableEntity(re.getMessage());
            } else if (e.getCause() instanceof ApiException ae) {
                throw new UnprocessableEntity(ae.getMessage(), ae);
            } else {
                throw new InternalErrorException();
            }
        } catch (Exception ex) {
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/user/")
    public void updateExtendsUser(@RequestBody GosUserControllerDTO user) {
        try {
            gossanUserDetailsManager.updateExtendsUser(user.toGosUserDTO());
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ApiException ae) {
                throw new UnprocessableEntity(ae.getMessage(), ae);
            } else {
                throw new InternalErrorException();
            }
        } catch (Exception ex) {
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/user/find-user-name/{username}")
    public GosUserControllerDTO findUserByUserName(@PathVariable String username) {
        GosUserDTO gosUser = gossanUserDetailsManager.findUserByUserName(username);
        if (gosUser != null) {
            return new GosUserControllerDTO(gosUser);
        }
        return null;
    }

    @PostMapping(path = "/user/find")
    public List<UserNodeData> findUser(@RequestBody UserNodeData filtro) {
        return gossanUserDetailsManager.findUser(filtro);
    }

    @GetMapping(path = "/user/find-all")
    public List<GosUserControllerDTO> findAllUserNames() {
        return gossanUserDetailsManager.findAllUserNames().stream().map(GosUserControllerDTO::new).toList();
    }

    @DeleteMapping(path = "/user/{username}")
    public void deleteUser(@PathVariable String username) {
        gossanUserDetailsManager.deleteUser(username);
    }

    /** AUTH | GRUPOS **/
    @PostMapping(path = "/grupo/")
    public void createGroup(@RequestBody GroupDTO groupDTO) {
        gossanUserDetailsManager.createGroup(groupDTO.getGroup(), new ArrayList<>());
    }

    @GetMapping(path = "/grupo/names")
    public List<String> findAllGroups() {
        return gossanUserDetailsManager.findAllGroups();
    }

    @GetMapping(path = "/grupo/{grupo}/authorities")
    public List<String> findGroupAuthorities(@PathVariable String grupo) {
        List<String> authList = new ArrayList<>();
        List<GrantedAuthority> grantedAuthList = gossanUserDetailsManager.findGroupAuthorities(grupo);
        if (grantedAuthList != null && !grantedAuthList.isEmpty())
            for (GrantedAuthority ga : grantedAuthList) {
                authList.add(ga.getAuthority());
            }

        return authList;
    }

    @DeleteMapping(path = "/grupo/{grupo}")
    public void deleteGroup(@PathVariable String grupo) {
        gossanUserDetailsManager.deleteGroup(grupo);
    }

    @DeleteMapping(path = "/grupo/{grupo}/user/{username}")
    public void removeUserFromGroup(@PathVariable String username, @PathVariable String grupo) {
        gossanUserDetailsManager.removeUserFromGroup(username, grupo);
    }

    @DeleteMapping(path = "/grupo/{grupo}/auth/{auth}")
    public void removeGroupAuthority(@PathVariable String auth, @PathVariable String grupo) {
        gossanUserDetailsManager.removeGroupAuthority(grupo, new SimpleGrantedAuthority(auth));

    }

    @PostMapping(path = "/grupo/{grupo}/user/{user}")
    public void addUserToGroup(@PathVariable String user, @PathVariable String grupo) {
        gossanUserDetailsManager.addUserToGroup(user, grupo);
    }

    @PostMapping(path = "/grupo/{grupo}/auth/{auth}")
    public void addGroupAuthority(@PathVariable String grupo, @PathVariable String auth) {
        gossanUserDetailsManager.addGroupAuthority(grupo, new SimpleGrantedAuthority(auth));
    }

    @GetMapping(path = "/auth/find-all")
    public List<String> findAllAuthorization() {
        return gossanUserDetailsManager.findAllAuthorization();
    }

    @PostMapping(path = "/auth/{authority}/{username}")
    public void addAutorization(@PathVariable String username, @PathVariable String authority) {
        gossanUserDetailsManager.addAutorization(username, authority);
    }

    @DeleteMapping(path = "/auth/{authority}/{username}")
    public void removeUserFromAutorization(@PathVariable String username, @PathVariable String authority) {
        gossanUserDetailsManager.removeUserFromAutorization(username, authority);
    }

    @GetMapping(path = "/auth/find-all-group-auth")
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return gossanUserDetailsManager.findAllGroupsWithAuthorization();
    }

    /** DOMINIOS **/
    @PostMapping(path = "/domain/")
    public void crearDominio(@RequestBody DomainDTO domain) {
        gossanUserDetailsManager.crearDominio(domain);
    }

    @PutMapping(path = "/domain/")
    public void actualizarDominio(@RequestBody DomainDTO domain) {
        gossanUserDetailsManager.actualizarDominio(domain);
    }

    @DeleteMapping(path = "/domain/{id}")
    public void eliminarDomino(@PathVariable Long id) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        gossanUserDetailsManager.eliminarDomino(d);
    }

    @GetMapping(path = "/domain/")
    public List<DomainDTO> obtenerDominios() {
        return gossanUserDetailsManager.obtenerDominios();
    }

    @PostMapping(path = "/domain/usuario")
    public void anadirDominios(@RequestBody GosUserDTO usuario) {
        gossanUserDetailsManager.anadirDominios(usuario);
    }

    @PostMapping(path = "/domain/default/{id}/usuario/{username}")
    public void marcarDominioPorDefecto(@PathVariable Long id, @PathVariable String username) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        gossanUserDetailsManager.marcarDominioPorDefecto(d, (GosUserDTO) GosUserDTO.withUsername(username).build());
    }

    @DeleteMapping(path = "/domain/{id}/usuario/{username}")
    public void eliminarDominoUsuario(@PathVariable Long id, @PathVariable String username) {
        DomainDTO d = new DomainDTO();
        d.setId(id);
        gossanUserDetailsManager.eliminarDominoUsuario(d, (GosUserDTO) GosUserDTO.withUsername(username).build());
    }

    @GetMapping(path = "/domain/usuario/{username}")
    public List<DomainDTO> dominiosDeUsuario(@PathVariable String username) {
        return gossanUserDetailsManager.dominiosDeUsuario((GosUserDTO) GosUserDTO.withUsername(username).build());
    }

}
