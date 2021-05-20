package es.gossan.be.security.business;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserCache;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.cache.NullUserCache;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.conn.ConnectionProfile;

public class GossanUserDetailsBusiness extends JdbcUserDetailsManager implements UserDetailsService, Serializable {

    private static final Logger logger = Logger.getLogger(GossanUserDetailsBusiness.class);
    /**
     * serial uid
     */
    private static final long serialVersionUID = 7806908955138872749L;

    private static final String COMODIN_SQL = "%";
    /**
     * Busca usuarios que cumplen con los tres filtros, nombre, activo y punto de acceso.
     */
    private static final String FIND_FILTER_AUTH_GOSUSER_SQL = "SELECT u.USERNAME, null as GROUP_NAME, a.AUTHORITY, u.ENABLED, u.DATASOURCE, u.personalname FROM users u LEFT JOIN  authorities a ON (u.USERNAME = a.USERNAME) ";
    private static final String FIND_FILTER_GROUP_GOSUSER_SQL = "SELECT u.USERNAME, g.GROUP_NAME, ga.AUTHORITY, u.ENABLED, u.DATASOURCE, u.personalname  FROM users u INNER JOIN  GROUP_MEMBERS gm ON (u.USERNAME = gm.USERNAME) INNER JOIN GROUPS g ON (g.ID = gm.GROUP_ID) LEFT JOIN GROUP_AUTHORITIES ga ON (ga.GROUP_ID = gm.GROUP_ID) ";
    private static final String WHERE_FILTER_AUTH_GRP_GOSUSER_SQL = " WHERE  u.USERNAME like ? and u.DATASOURCE like ? ";
    private static final String ADD_FILTER_ENABLE_GOSUSER_SQL = "and u.ENABLED = ? ";
    public static final String DEF_CREATE_GOSUSER_SQL = "insert into users (username, password, enabled, datasource, personalname) values (?,?,?,?,?)";
    public static final String FIND_ALL_AUTHORITIES = "SELECT DISTINCT AUTHORITY FROM (( SELECT DISTINCT auth.AUTHORITY FROM AUTHORITIES auth ) UNION ( SELECT DISTINCT auth.AUTHORITY FROM GROUP_AUTHORITIES auth )) ORDER BY AUTHORITY";
    public static final String ADD_AUTORIZATION = "INSERT INTO AUTHORITIES (USERNAME,AUTHORITY) VALUES (?,?)";
    public static final String REMOVE_AUTORIZATION = "DELETE FROM AUTHORITIES auth where auth.USERNAME = ? and auth.AUTHORITY = ? ";
    public static final String UPDATE_PERSONAL_USER_USER_SQL = "update users set personalname = ? where username = ?";
    public static final String UPDATE_EXTENDS_USER_SQL = "update users set password =?, enabled = ?, datasource = ?, personalname = ? where username = ?";
    public static final String FIND_GROUPS_WITH_AUTH_SQL = "SELECT grp.ID, grp.GROUP_NAME, auth.AUTHORITY FROM GROUPS grp LEFT JOIN GROUP_AUTHORITIES auth ON (grp.ID = auth.GROUP_ID) ORDER BY grp.GROUP_NAME, auth.AUTHORITY";
    public static final String DEF_DEL_USER_GROUP_MEMBERS = "delete from GROUP_MEMBERS  where USERNAME = ?";
    public static final String DEF_DEL_USER_AUTHORITIES = "delete from AUTHORITIES  where username = ? ";
    public static final String DEF_GOSUSER_INSERT_GROUP_SQL = "insert into groups (id, group_name) values ((select max(ID)+1 from groups), ?)";
    // Obitene a todos los usuarios activos dels sistema
    private static final String FIND_ALL_USERNAMES = "SELECT u.USERNAME, u.PERSONALNAME, u.DATASOURCE FROM users u WHERE u.ENABLED = 1  AND u.DATASOURCE = ?";

    // Dominios
    public static final String DEF_DOMAINS = "INSERT INTO DOMAINS (ID, NAME) VALUES (NVL((select max(ID)+1 from domains),1),  ?)";
    public static final String UPDATE_DOMAINS = "UPDATE DOMAINS SET NAME = ? WHERE ID = ?";
    public static final String DELETE_DOMAINS = "DELETE FROM DOMAINS WHERE ID = ? ";
    public static final String SELECT_DOMAINS = "SELECT ID, NAME FROM DOMAINS ";
    public static final String DEF_USERDOMAINS = "INSERT INTO USERS_DOMAINS (DOMAIN_ID,USERNAME,DF) VALUES (?,?,?)";
    public static final String UPDATE_USERDOMAINS = "UPDATE USERS_DOMAINS SET DF= ? WHERE DOMAIN_ID = ? AND USERNAME = ? ";
    public static final String DELETE_USERDOMAINS = "DELETE FROM USERS_DOMAINS WHERE DOMAIN_ID = ? AND USERNAME = ? ";
    public static final String DELETE_USERDOMAINS_USER = "DELETE FROM USERS_DOMAINS WHERE USERNAME = ? ";
    public static final String SELECT_USERDOMAINS = "SELECT DU.DOMAIN_ID,DU.USERNAME,DU.DF, D.NAME FROM USERS_DOMAINS DU INNER JOIN DOMAINS D ON (DU.DOMAIN_ID = D.ID) WHERE DU.USERNAME = ? ";

    private ContextApp contextApp;
    private IUtilsMessages utilsMessages;
    private UserCache userCache = new NullUserCache();

    public GossanUserDetailsBusiness() {
        setInsertGroupSql(DEF_GOSUSER_INSERT_GROUP_SQL);
        setUserCache(userCache);
    }

    /**
     * Se sobreescrbie el metodo cargar usuario para que devuelva los datos necesarios para la aplicación.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetails> users = loadUsersByUsername(username);

        if (users.size() == 0) {
            logger.debug("Query returned no results for user '" + username + "'");

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        GosUserDTO user = (GosUserDTO) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<GrantedAuthority>();

        dbAuthsSet.addAll(loadUserAuthorities(user.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(user.getUsername()));

        List<GrantedAuthority> dbAuths = new ArrayList<GrantedAuthority>(dbAuthsSet);

        addCustomAuthorities(user.getUsername(), dbAuths);

        if (dbAuths.size() == 0) {
            logger.debug("User '" + username + "' has no authorities and will be treated as 'not found'");

            throw new UsernameNotFoundException(
                    messages.getMessage("JdbcDaoImpl.noAuthority", new Object[] { username }, "User {0} has no GrantedAuthority"));
        }

        GosUserDTO g = GosUserDTO.build(dbAuths).withUsername(user.getUsername()).withPassword(user.getPassword()).withEnabled(user.isEnabled())
                .withAccountNonExpired(user.isAccountNonExpired()).withAccountNonLocked(user.isAccountNonLocked())
                .withCredentialsNonExpired(user.isCredentialsNonExpired()).withSessionProfile(user.getConnectionProfile())
                .withPersonalName(user.getPersonalName());

        try {
            g.setDominios(this.dominiosDeUsuario(g));
        } catch (Throwable th) {
            logger.error(th.getMessage(), th);
            g = GosUserDTO.build(AuthorityUtils.NO_AUTHORITIES).withUsername(g.getUsername()).withPassword(g.getPassword()).withEnabled(g.isEnabled())
                    .withAccountNonExpired(false).withAccountNonLocked(false).withCredentialsNonExpired(false)
                    .withSessionProfile(g.getConnectionProfile()).withPersonalName(g.getPersonalName());

        }
        return g;
    }

    /**
     * Sobreescribimos el método que obtiene el usuario para que recupera la información del nombre usuario y datasource.
     */
    @Override
    protected List<UserDetails> loadUsersByUsername(String username) {
        return getJdbcTemplate().query(super.getUsersByUsernameQuery(), new String[] { username }, new RowMapper<UserDetails>() {
            public UserDetails mapRow(ResultSet rs, int rowNum) throws SQLException {
                String username = rs.getString(1);
                String password = rs.getString(2);
                boolean enabled = rs.getBoolean(3);
                String jdbc = rs.getString(4);
                String personalName = rs.getString(5);
                // return new GosUserDTO(username, password, enabled, true, true, true, jdbc, personalName, AuthorityUtils.NO_AUTHORITIES);
                return GosUserDTO.build(AuthorityUtils.NO_AUTHORITIES).withUsername(username).withPassword(password).withEnabled(enabled)
                        .withAccountNonExpired(true).withAccountNonLocked(true).withCredentialsNonExpired(true)
                        .withSessionProfile(ConnectionProfile.inverse(jdbc)).withPersonalName(personalName);
            }

        });
    }

    public GosUserDTO findUserByUserName(String username) {
        List<UserDetails> users = loadUsersByUsername(username);
        GosUserDTO user = null;

        if (users.size() == 0) {
            logger.debug("Query returned no results for user '" + username + "'");

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        user = (GosUserDTO) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<GrantedAuthority>();

        dbAuthsSet.addAll(loadUserAuthorities(user.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(user.getUsername()));
        List<GrantedAuthority> dbAuths = new ArrayList<GrantedAuthority>(dbAuthsSet);

        return GosUserDTO.build(dbAuths).withUsername(user.getUsername()).withPassword(user.getPassword()).withEnabled(user.isEnabled())
                .withAccountNonExpired(user.isAccountNonExpired()).withAccountNonLocked(user.isAccountNonLocked())
                .withCredentialsNonExpired(user.isCredentialsNonExpired()).withSessionProfile(user.getConnectionProfile())
                .withPersonalName(user.getPersonalName());

    }

    public void createUser(final UserDTO dto) throws RuleException, BusinessException {

        GosUserDTO user = GosUserDTO.build(dto);

        if (validateUser((GosUserDTO) user)) {

            if (userExists(user.getUsername())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_USER_EXIST));
            } else {

                getJdbcTemplate().update(DEF_CREATE_GOSUSER_SQL, new PreparedStatementSetter() {
                    public void setValues(PreparedStatement ps) throws SQLException {
                        GosUserDTO GosUserDTO = null;
                        GosUserDTO = (GosUserDTO) user;
                        ps.setString(1, StringUtils.upperCase(GosUserDTO.getUsername()));
                        ps.setString(2, GosUserDTO.getPassword());
                        ps.setBoolean(3, GosUserDTO.isEnabled());
                        ps.setString(4, StringUtils.upperCase(GosUserDTO.getConnectionProfile().name()));
                        ps.setString(5, GosUserDTO.getPersonalName());
                    }

                });

                insertUserAuthorities(user);
            }
            ;
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }

    }

    /**
     * Busca a los usuarios que cumplen con las condiciones de filtrado. Si los valores son vacíos devuelven todos los registros.
     * 
     * @param filtro
     *            filtra por nombre, activo y punto de acceso.
     * @return listado de usuarios con grupos y autorizaciones.
     */
    public List<UserNodeData> findUser(UserNodeData filtro) {

        // Nota: hay que doblar los parmámetros al usar un unión con las mismas entradas. Por tanto como tenemos dos filtros para el caso de no
        // informar el valor activo introducimos 4 valores uno por cada ? y en el otro caso 6.
        Object[] params = filtro.getEnable() == null
                ? new Object[] { StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + filtro.getAccess() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + filtro.getAccess() + COMODIN_SQL }

                : new Object[] { StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + filtro.getAccess() + COMODIN_SQL, filtro.getEnable(),
                        StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + filtro.getAccess() + COMODIN_SQL, filtro.getEnable() };

        logger.debug("Filtro Enabled: " + String.valueOf(filtro.getEnable()));
        if (logger.isDebugEnabled() && params != null) {
            String values = "";
            for (int i = 0; i < params.length; i++) {
                values += String.valueOf(params[i]) + ", ";
            }
            logger.debug("Filtros:  [" + values.substring(0, values.length() - 2) + "]");
        }
        // Ha sido necesario usar un unición para devolver en una única consulta todos las autorizaciones del usuario.
        String where = filtro.getEnable() == null ? WHERE_FILTER_AUTH_GRP_GOSUSER_SQL
                : WHERE_FILTER_AUTH_GRP_GOSUSER_SQL + ADD_FILTER_ENABLE_GOSUSER_SQL;
        String query = "(" + FIND_FILTER_AUTH_GOSUSER_SQL + where + " ) UNION ( " + FIND_FILTER_GROUP_GOSUSER_SQL + where
                + " ) ORDER BY GROUP_NAME, AUTHORITY ";

        return getJdbcTemplate().query(query, params, new RowMapper<UserNodeData>() {
            public UserNodeData mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new UserNodeData(StringUtils.upperCase(rs.getString(1)), StringUtils.upperCase(rs.getString(2)),
                        StringUtils.upperCase(rs.getString(3)), rs.getBoolean(4), StringUtils.upperCase(rs.getString(5)), rs.getString(6));
            }

        });
    }

    public void updateExtendsUser(final GosUserDTO user) {

        getJdbcTemplate().update(UPDATE_EXTENDS_USER_SQL, new PreparedStatementSetter() {
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, user.getPassword());
                ps.setBoolean(2, user.isEnabled());
                ps.setString(3, StringUtils.upperCase(user.getConnectionProfile().name()));
                ps.setString(4, user.getPersonalName());
                ps.setString(5, user.getUsername());
            }
        });

    }

    public void removeUserFromGroup(final String username, final String group) {
        logger.debug("Removing user '" + username + "' to group '" + group + "'");

        final int id = findGroupId(group);

        getJdbcTemplate().update(DEF_DELETE_GROUP_MEMBER_SQL, new PreparedStatementSetter() {
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setInt(1, id);
                ps.setString(2, username);
            }
        });

        userCache.removeUserFromCache(username);
    }

    private int findGroupId(String group) {
        return getJdbcTemplate().queryForObject(DEF_FIND_GROUP_ID_SQL, Integer.class, group);
    }

    public void crearDominio(final DomainDTO domain) {
        getJdbcTemplate().update(DEF_DOMAINS, domain.getName());
    }

    public void actualizarDominio(final DomainDTO domain) {
        getJdbcTemplate().update(UPDATE_DOMAINS, domain.getName(), domain.getId());
    }

    public void eliminarDomino(final DomainDTO d) {
        getJdbcTemplate().update(DELETE_DOMAINS, d.getId());
    }

    public List<DomainDTO> obtenerDominios() {
        return getJdbcTemplate().query(SELECT_DOMAINS, new RowMapper<DomainDTO>() {
            @Override
            public DomainDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                DomainDTO dto = new DomainDTO();
                dto.setId(rs.getLong("ID"));
                dto.setName(rs.getString("NAME"));
                return dto;
            }
        });
    }

    public void anadirDominios(final GosUserDTO usuario) {
        if (usuario != null && usuario.getDominios() != null && !usuario.getDominios().isEmpty()) {
            for (DomainDTO d : usuario.getDominios()) {
                getJdbcTemplate().update(DEF_USERDOMAINS, d.getId(), usuario.getUsername(), (d.getDf() != null && d.getDf().intValue() == 1) ? 1 : 0);
            }
        }
    }

    public void marcarDominioPorDefecto(final DomainDTO d, final GosUserDTO usuario) {
        getJdbcTemplate().update(UPDATE_USERDOMAINS, (d.getDf() != null && d.getDf().intValue() == 1) ? 1 : 0, d.getId(), usuario.getUsername());
    }

    public void eliminarDominoUsuario(final DomainDTO d, final GosUserDTO usuario) {
        getJdbcTemplate().update(DELETE_USERDOMAINS, d.getId(), usuario.getUsername());
    }

    public List<DomainDTO> dominiosDeUsuario(GosUserDTO user) {
        return getJdbcTemplate().query(SELECT_USERDOMAINS, new Object[] { user.getUsername() }, new RowMapper<DomainDTO>() {
            @Override
            public DomainDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                DomainDTO dto = new DomainDTO();
                dto.setId(rs.getLong("DOMAIN_ID"));
                dto.setDf(rs.getInt("DF"));
                if (rs.wasNull()) {
                    dto.setDf(null);
                }
                dto.setName(rs.getString("NAME"));
                return dto;
            }
        });
    }

    private void insertUserAuthorities(UserDetails user) {
        for (GrantedAuthority auth : user.getAuthorities()) {
            getJdbcTemplate().update(DEF_INSERT_AUTHORITY_SQL, user.getUsername(), auth.getAuthority());
        }
    }

    private boolean validateUser(GosUserDTO user) {
        return (user != null && !StringUtils.isBlank(user.getPassword()) && !StringUtils.isBlank(user.getUsername())
                && user.getUsername().matches("\\w+") && user.getPassword().length() >= 4 && user.getPassword().length() <= 50
                && user.getUsername().length() >= 4 && user.getUsername().length() <= 50 && user.getConnectionProfile() != null
                && !user.getConnectionProfile().equals(ConnectionProfile.NOT_DEFINED) && !StringUtils.isBlank(user.getPersonalName())
                && user.getPersonalName().length() <= 80);
    }

    /**
     * Devuelve el listado de usuarios
     * 
     * @param filtro
     *            filtra por nombre, activo y punto de acceso.
     * @return listado de usuarios con grupos y autorizaciones.
     */
    public List<GosUserDTO> findAllUserNames() {

        return getJdbcTemplate().query(FIND_ALL_USERNAMES, new Object[] { contextApp.getProfile().name() }, new RowMapper<GosUserDTO>() {
            public GosUserDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                GosUserDTO g = GosUserDTO.build(AuthorityUtils.NO_AUTHORITIES).withUsername(rs.getString(1)).withPassword("");
                g.setPersonalName(rs.getString(2));
                g.setConnectionProfile(ConnectionProfile.inverse(rs.getString(3)));
                return g;
            }

        });
    }

    /**
     * Devuelve el listado de autorizaciones disponibles en bbdd.
     * 
     * @return listado de autorizaciones.
     */
    public List<String> findAllAuthorization() {
        return getJdbcTemplate().query(FIND_ALL_AUTHORITIES, new Object[] {}, new RowMapper<String>() {
            public String mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getString(1);
            }
        });
    }

    /**
     * Añade una autorización al usuario
     * 
     * @param username
     *            usuario objeto.
     * @param authority
     *            autorización.
     */
    public void addAutorization(String username, String authority) {
        getJdbcTemplate().update(ADD_AUTORIZATION, username, authority);
    }

    /**
     * Borra una autorizacion del usuario indicado.
     * 
     * @param username
     *            usuario
     * @param authority
     *            autorización a borrar.
     */
    public void removeUserFromAutorization(String username, String authority) {
        getJdbcTemplate().update(REMOVE_AUTORIZATION, username, authority);
    }

    /**
     * Actualiza nobmre y apellidos del usuario.
     * 
     * @param username
     *            usuario
     * @param name
     *            nombre y apellidos del usuario.
     */
    public void updatePersonalNameFormUser(String username, String name) {
        getJdbcTemplate().update(UPDATE_PERSONAL_USER_USER_SQL, name, username);
    }

    /**
     * Devuelve un registro por cada autorización de cada grupo.
     * 
     * @return listado de autorizacioens y grupos.
     */
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return getJdbcTemplate().query(FIND_GROUPS_WITH_AUTH_SQL, new Object[] {}, new RowMapper<GroupDTO>() {
            public GroupDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new GroupDTO(rs.getLong(1), StringUtils.upperCase(rs.getString(2)), StringUtils.upperCase(rs.getString(3)));
            }
        });
    }

    @Override
    public void deleteUser(String username) {
        getJdbcTemplate().update(DEF_DEL_USER_GROUP_MEMBERS, username);
        getJdbcTemplate().update(DEF_DEL_USER_AUTHORITIES, username);
        getJdbcTemplate().update(DELETE_USERDOMAINS_USER, username);
        super.deleteUser(username);
    }

    public List<String> findAllGroups() {
        return getJdbcTemplate().queryForList(DEF_FIND_GROUPS_SQL, String.class);
    }

    public IUtilsMessages getUtilsMessages() {
        return utilsMessages;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public ContextApp getContextApp() {
        return contextApp;
    }

    public void setContextApp(ContextApp contextApp) {
        this.contextApp = contextApp;
    }
}
