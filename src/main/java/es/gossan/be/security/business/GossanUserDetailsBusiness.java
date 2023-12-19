package es.gossan.be.security.business;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.be.error.management.IClassErrorEnum;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.conn.ConnectionProfile;

public class GossanUserDetailsBusiness extends JdbcUserDetailsManager implements UserDetailsService, Serializable {

    private static final Logger log = Logger.getLogger(GossanUserDetailsBusiness.class);

    private static final long serialVersionUID = 7806908955138872749L;

    private static final String COMODIN_SQL = "%";
    // Busca usuarios que cumplen con los tres filtros, nombre, activo y punto de acceso.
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
    // Obitene a todos los usuarios activos del sistema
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

    public static final String USER_NAME = "userName";
    public static final String PASSWORD = "password";
    public static final String PERSONAL_NAME = "personalName";
    public static final String CONNECTION_PROFILE = "connectionProfile";

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: El nombre de usuario debe contener caracteres de tipo dígito, letra, guión bajo, punto, arroba o guión
         */
        ERROR_1001("1001", "El nombre de usuario debe contener caracteres de tipo dígito, letra, guión bajo, punto, arroba o guión"), //
        /**
         * Description: El campo password debe tener al menos ocho caracteres y una letra mayúscula, una letra minúscula y un número
         */
        ERROR_1002("1002", "El campo password debe tener al menos ocho caracteres y una letra mayúscula, una letra minúscula y un número"), //
        /**
         * Description: El perfil de conexión no está definido
         */
        ERROR_1003("1003", "El perfil de conexión no está definido"), //

        ;

        private final String code;
        private final String description;

        private ClassErrorEnum(String code, String description) {
            this.code = code;
            this.description = description;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + description;
        }
    }

    private ContextApp contextApp;
    private IUtilsMessages utilsMessages;
    private UserCache userCache = new NullUserCache();

    public GossanUserDetailsBusiness() {
        setInsertGroupSql(DEF_GOSUSER_INSERT_GROUP_SQL);
        setUserCache(userCache);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetails> users = loadUsersByUsername(username);

        if (users.isEmpty()) {
            log.debug("Query returned no results for user '" + username + "'");

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        GosUserDTO user = (GosUserDTO) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        dbAuthsSet.addAll(loadUserAuthorities(user.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(user.getUsername()));

        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        addCustomAuthorities(user.getUsername(), dbAuths);

        if (dbAuths.isEmpty()) {
            log.debug("User '" + username + "' has no authorities and will be treated as 'not found'");

            throw new UsernameNotFoundException(
                    messages.getMessage("JdbcDaoImpl.noAuthority", new Object[] { username }, "User {0} has no GrantedAuthority"));
        }

        GosUserDTO g = GosUserDTO.build(dbAuths).withUsername(user.getUsername()).withPassword(user.getPassword()).withEnabled(user.isEnabled())
                .withAccountNonExpired(user.isAccountNonExpired()).withAccountNonLocked(user.isAccountNonLocked())
                .withCredentialsNonExpired(user.isCredentialsNonExpired()).withSessionProfile(user.getConnectionProfile())
                .withPersonalName(user.getPersonalName());

        try {
            g.setDominios(this.dominiosDeUsuario(g));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            g = GosUserDTO.build(AuthorityUtils.NO_AUTHORITIES).withUsername(g.getUsername()).withPassword(g.getPassword()).withEnabled(g.isEnabled())
                    .withAccountNonExpired(false).withAccountNonLocked(false).withCredentialsNonExpired(false)
                    .withSessionProfile(g.getConnectionProfile()).withPersonalName(g.getPersonalName());

        }
        return g;
    }

    @Override
    protected List<UserDetails> loadUsersByUsername(String username) {
        return getJdbcTemplate().query(super.getUsersByUsernameQuery(), new String[] { username }, new RowMapper<UserDetails>() {
            @Override
            public UserDetails mapRow(ResultSet rs, int rowNum) throws SQLException {
                String username = rs.getString(1);
                String password = rs.getString(2);
                boolean enabled = rs.getBoolean(3);
                String jdbc = rs.getString(4);
                String personalName = rs.getString(5);
                return GosUserDTO.build(AuthorityUtils.NO_AUTHORITIES).withUsername(username).withPassword(password).withEnabled(enabled)
                        .withAccountNonExpired(true).withAccountNonLocked(true).withCredentialsNonExpired(true)
                        .withSessionProfile(ConnectionProfile.inverse(jdbc)).withPersonalName(personalName);
            }

        });
    }

    public GosUserDTO findUserByUserName(String username) {
        List<UserDetails> users = loadUsersByUsername(username);
        GosUserDTO user = null;

        if (users.isEmpty()) {
            log.debug("Query returned no results for user '" + username + "'");

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        user = (GosUserDTO) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        dbAuthsSet.addAll(loadUserAuthorities(user.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(user.getUsername()));
        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        return GosUserDTO.build(dbAuths).withUsername(user.getUsername()).withPassword(user.getPassword()).withEnabled(user.isEnabled())
                .withAccountNonExpired(user.isAccountNonExpired()).withAccountNonLocked(user.isAccountNonLocked())
                .withCredentialsNonExpired(user.isCredentialsNonExpired()).withSessionProfile(user.getConnectionProfile())
                .withPersonalName(user.getPersonalName());

    }

    public List<UserNodeData> findUser(UserNodeData filtro) {

        // Nota: hay que doblar los parmámetros al usar un unión con las mismas entradas. Por tanto como tenemos dos filtros para el caso de no
        // informar el valor activo introducimos 4 valores uno por cada ? y en el otro caso 6.
        String paramName = StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL;
        String paramAccess = StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL
                : COMODIN_SQL + StringUtils.upperCase(filtro.getAccess()) + COMODIN_SQL;
        Object[] params = filtro.getEnable() == null //
                ? new Object[] { paramName, paramAccess, paramName, paramAccess } //
                : new Object[] { paramName, paramAccess, filtro.getEnable(), paramName, paramAccess, filtro.getEnable() };

        log.debug("Filtro Enabled: " + filtro.getEnable());
        if (log.isDebugEnabled()) {
            StringBuilder values = new StringBuilder();
            for (int i = 0; i < params.length; i++) {
                values.append(String.valueOf(params[i]));
            }
            log.debug("Filtros:  [" + values.substring(0, values.length() - 2) + "]");
        }

        // Ha sido necesario usar un unición para devolver en una única consulta todos las autorizaciones del usuario.
        String where = filtro.getEnable() == null ? WHERE_FILTER_AUTH_GRP_GOSUSER_SQL
                : WHERE_FILTER_AUTH_GRP_GOSUSER_SQL + ADD_FILTER_ENABLE_GOSUSER_SQL;
        String query = "(" + FIND_FILTER_AUTH_GOSUSER_SQL + where + " ) UNION ( " + FIND_FILTER_GROUP_GOSUSER_SQL + where
                + " ) ORDER BY GROUP_NAME, AUTHORITY ";

        return getJdbcTemplate().query(query, params, new RowMapper<UserNodeData>() {
            @Override
            public UserNodeData mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new UserNodeData(StringUtils.upperCase(rs.getString(1)), //
                        StringUtils.upperCase(rs.getString(2)), //
                        StringUtils.upperCase(rs.getString(3)), //
                        rs.getBoolean(4), //
                        StringUtils.upperCase(rs.getString(5)), //
                        rs.getString(6));
            }
        });
    }

    public List<GosUserDTO> findAllUserNames() {

        return getJdbcTemplate().query(FIND_ALL_USERNAMES, new Object[] { contextApp.getProfile().name() }, new RowMapper<GosUserDTO>() {
            @Override
            public GosUserDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                GosUserDTO g = GosUserDTO.build(AuthorityUtils.NO_AUTHORITIES).withUsername(rs.getString(1)).withPassword("");
                g.setPersonalName(rs.getString(2));
                g.setConnectionProfile(ConnectionProfile.inverse(rs.getString(3)));
                return g;
            }

        });
    }

    public void createUser(final UserDTO dto) throws RuleException, ApiException {

        GosUserDTO user = GosUserDTO.build(dto);
        validateUser(user);

        if (userExists(user.getUsername())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_USER_EXIST));
        } else {

            getJdbcTemplate().update(DEF_CREATE_GOSUSER_SQL, new PreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps) throws SQLException {
                    GosUserDTO gosUserDTO = user;
                    ps.setString(1, StringUtils.upperCase(gosUserDTO.getUsername()));
                    ps.setString(2, gosUserDTO.getPassword());
                    ps.setBoolean(3, gosUserDTO.isEnabled());
                    ps.setString(4, StringUtils.upperCase(gosUserDTO.getConnectionProfile().name()));
                    ps.setString(5, gosUserDTO.getPersonalName());
                }
            });
            insertUserAuthorities(user);
        }
    }

    private void insertUserAuthorities(UserDetails user) {
        for (GrantedAuthority auth : user.getAuthorities()) {
            getJdbcTemplate().update(DEF_INSERT_AUTHORITY_SQL, user.getUsername(), auth.getAuthority());
        }
    }

    public void updateExtendsUser(final GosUserDTO user) throws ApiException {
        validateUser(user);
        getJdbcTemplate().update(UPDATE_EXTENDS_USER_SQL, new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, user.getPassword());
                ps.setBoolean(2, user.isEnabled());
                ps.setString(3, StringUtils.upperCase(user.getConnectionProfile().name()));
                ps.setString(4, user.getPersonalName());
                ps.setString(5, user.getUsername());
            }
        });

    }

    private void validateUser(GosUserDTO user) throws ApiException {
        if (user == null)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0001);
        if (StringUtils.isBlank(user.getUsername()))
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0002, USER_NAME);
        if (!user.getUsername().matches("[\\w\\.@-]+"))
            throw new ApiException(ClassIdEnum.CLASS_0013, ClassErrorEnum.ERROR_1001);
        if (user.getUsername().length() < 4)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0006, USER_NAME, 4);
        if (user.getUsername().length() > 50)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0007, USER_NAME, 50);
        if (StringUtils.isBlank(user.getPassword()))
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0002, PASSWORD);
        if (!checkPasswordWithRegex(user.getPassword()))
            throw new ApiException(ClassIdEnum.CLASS_0013, ClassErrorEnum.ERROR_1002);
        if (user.getPassword().length() > 50)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0007, PASSWORD, 50);
        if (StringUtils.isBlank(user.getPersonalName()))
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0002, PERSONAL_NAME);
        if (user.getPersonalName().length() > 80)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0007, PERSONAL_NAME, 80);
        if (user.getConnectionProfile() == null)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0002, CONNECTION_PROFILE);
        if (user.getConnectionProfile().equals(ConnectionProfile.NOT_DEFINED))
            throw new ApiException(ClassIdEnum.CLASS_0013, ClassErrorEnum.ERROR_1003);
    }

    public static boolean checkPasswordWithRegex(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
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

    public List<String> findAllAuthorization() {
        return getJdbcTemplate().query(FIND_ALL_AUTHORITIES, new Object[] {}, new RowMapper<String>() {
            @Override
            public String mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getString(1);
            }
        });
    }

    public void addAutorization(String username, String authority) {
        getJdbcTemplate().update(ADD_AUTORIZATION, username, authority);
    }

    public void removeUserFromAutorization(String username, String authority) {
        getJdbcTemplate().update(REMOVE_AUTORIZATION, username, authority);
    }

    public void updatePersonalNameFormUser(String username, String name) {
        getJdbcTemplate().update(UPDATE_PERSONAL_USER_USER_SQL, name, username);
    }

    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return getJdbcTemplate().query(FIND_GROUPS_WITH_AUTH_SQL, new Object[] {}, new RowMapper<GroupDTO>() {
            @Override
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

    @Override
    public List<String> findAllGroups() {
        return getJdbcTemplate().queryForList(DEF_FIND_GROUPS_SQL, String.class);
    }

    @Override
    public void removeUserFromGroup(final String username, final String group) {
        log.debug("Removing user '" + username + "' to group '" + group + "'");

        final int id = findGroupId(group);

        getJdbcTemplate().update(DEF_DELETE_GROUP_MEMBER_SQL, new PreparedStatementSetter() {
            @Override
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
