package es.gossan.be.security.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import es.gossan.be.core.BasicController;
import es.gossan.be.security.dto.GosUserControllerDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.security.business.IGossanUserDetailsManager;
import es.gossan.kernel.security.dto.GosUserDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_USERMANAGER)
public class ControllerUserManager {

    private static Logger logger = LoggerFactory.getLogger(ControllerUserManager.class);

    private final IGossanUserDetailsManager gossanUserDetailsManager;

    @Autowired
    public ControllerUserManager(IGossanUserDetailsManager gossanUserDetailsManager) {
        super();

        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

    @PostMapping(path = "/user/")
    public void createUser(@RequestBody GosUserControllerDTO user) {
        try {
            gossanUserDetailsManager.createUser(user.toGosUserDTO());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @PutMapping(path = "/user/")
    public void updateExtendsUser(@RequestBody GosUserControllerDTO user) {
        try {
            gossanUserDetailsManager.updateExtendsUser(user.toGosUserDTO());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @GetMapping(path = "/user/find-user-name/{username}")
    public GosUserControllerDTO findUserByUserName(@PathVariable String username) {
        try {
            GosUserDTO gosUser = gossanUserDetailsManager.findUserByUserName(username);
            if (gosUser != null)
                return new GosUserControllerDTO(gosUser);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return null;
    }

    @PostMapping(path = "/user/find")
    public List<UserNodeData> findUser(@RequestBody UserNodeData filtro) {
        try {
            return gossanUserDetailsManager.findUser(filtro);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    @GetMapping(path = "/user/find-all")
    public List<GosUserControllerDTO> findAllUserNames() {
        try {
            return gossanUserDetailsManager.findAllUserNames().stream().map(GosUserControllerDTO::new).toList();
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    @DeleteMapping(path = "/user/{username}")
    public void deleteUser(@PathVariable String username) {
        try {
            gossanUserDetailsManager.deleteUser(username);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    /** AUTH | GRUPOS **/
    @PostMapping(path = "/grupo/")
    public void createGroup(@RequestBody GroupDTO groupDTO) {
        try {
            gossanUserDetailsManager.createGroup(groupDTO.getGroup(), new ArrayList<>());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @GetMapping(path = "/grupo/names")
    public List<String> findAllGroups() {
        try {
            return gossanUserDetailsManager.findAllGroups();
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    @GetMapping(path = "/grupo/{grupo}/authorities")
    public List<String> findGroupAuthorities(@PathVariable String grupo) {
        try {
            List<String> authList = new ArrayList<>();
            List<GrantedAuthority> grantedAuthList = gossanUserDetailsManager.findGroupAuthorities(grupo);
            if (grantedAuthList != null && !grantedAuthList.isEmpty())
                for (GrantedAuthority ga : grantedAuthList) {
                    authList.add(ga.getAuthority());
                }

            return authList;
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    @DeleteMapping(path = "/grupo/{grupo}")
    public void deleteGroup(@PathVariable String grupo) {
        try {
            gossanUserDetailsManager.deleteGroup(grupo);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @DeleteMapping(path = "/grupo/{grupo}/user/{username}")
    public void removeUserFromGroup(@PathVariable String username, @PathVariable String grupo) {
        try {
            gossanUserDetailsManager.removeUserFromGroup(username, grupo);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @DeleteMapping(path = "/grupo/{grupo}/auth/{auth}")
    public void removeGroupAuthority(@PathVariable String auth, @PathVariable String grupo) {
        try {
            gossanUserDetailsManager.removeGroupAuthority(grupo, new SimpleGrantedAuthority(auth));
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @PostMapping(path = "/grupo/{grupo}/user/{user}")
    public void addUserToGroup(@PathVariable String user, @PathVariable String grupo) {
        try {
            gossanUserDetailsManager.addUserToGroup(user, grupo);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @PostMapping(path = "/grupo/{grupo}/auth/{auth}")
    public void addGroupAuthority(@PathVariable String grupo, @PathVariable String auth) {
        try {
            gossanUserDetailsManager.addGroupAuthority(grupo, new SimpleGrantedAuthority(auth));
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @GetMapping(path = "/auth/find-all")
    public List<String> findAllAuthorization() {
        try {
            return gossanUserDetailsManager.findAllAuthorization();
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    @PostMapping(path = "/auth/{authority}/{username}")
    public void addAutorization(@PathVariable String username, @PathVariable String authority) {
        try {
            gossanUserDetailsManager.addAutorization(username, authority);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @DeleteMapping(path = "/auth/{authority}/{username}")
    public void removeUserFromAutorization(@PathVariable String username, @PathVariable String authority) {
        try {
            gossanUserDetailsManager.removeUserFromAutorization(username, authority);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @GetMapping(path = "/auth/find-all-group-auth")
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        try {
            return gossanUserDetailsManager.findAllGroupsWithAuthorization();
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    /** DOMINIOS **/
    @PostMapping(path = "/domain/")
    public void crearDominio(@RequestBody DomainDTO domain) {
        try {
            gossanUserDetailsManager.crearDominio(domain);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @PutMapping(path = "/domain/")
    public void actualizarDominio(@RequestBody DomainDTO domain) {
        try {
            gossanUserDetailsManager.actualizarDominio(domain);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @DeleteMapping(path = "/domain/{id}")
    public void eliminarDomino(@PathVariable Long id) {
        try {
            DomainDTO d = new DomainDTO();
            d.setId(id);
            gossanUserDetailsManager.eliminarDomino(d);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @GetMapping(path = "/domain/")
    public List<DomainDTO> obtenerDominios() {
        try {
            return gossanUserDetailsManager.obtenerDominios();
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

    @PostMapping(path = "/domain/usuario")
    public void anadirDominios(@RequestBody GosUserDTO usuario) {
        try {
            gossanUserDetailsManager.anadirDominios(usuario);
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @PostMapping(path = "/domain/default/{id}/usuario/{username}")
    public void marcarDominioPorDefecto(@PathVariable Long id, @PathVariable String username) {
        try {
            DomainDTO d = new DomainDTO();
            d.setId(id);
            gossanUserDetailsManager.marcarDominioPorDefecto(d, (GosUserDTO) GosUserDTO.withUsername(username).build());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @DeleteMapping(path = "/domain/{id}/usuario/{username}")
    public void eliminarDominoUsuario(@PathVariable Long id, @PathVariable String username) {
        try {
            DomainDTO d = new DomainDTO();
            d.setId(id);
            gossanUserDetailsManager.eliminarDominoUsuario(d, (GosUserDTO) GosUserDTO.withUsername(username).build());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @GetMapping(path = "/domain/usuario/{username}")
    public List<DomainDTO> dominiosDeUsuario(@PathVariable String username) {
        try {
            return gossanUserDetailsManager.dominiosDeUsuario((GosUserDTO) GosUserDTO.withUsername(username).build());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }

        return Collections.emptyList();
    }

}
