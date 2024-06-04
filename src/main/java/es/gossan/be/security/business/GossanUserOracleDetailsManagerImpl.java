package es.gossan.be.security.business;

import es.gossan.common.dto.security.DomainDTO;

public class GossanUserOracleDetailsManagerImpl extends GossanUserBaseDetailsManagerImpl {

    private static final long serialVersionUID = 7176100789441790306L;

    private static final String DEF_DOMAINS = "INSERT INTO DOMAINS (ID,NAME) VALUES (GSUSER_SEQ_DOMAIN.nextVal, ?)";
    private static final String INSERT_GROUP_MEMBER_SQL = "insert into group_members (id,group_id, username) values (GSUSER_SEQ_GROUP_MEMBERS.nextVal,?,?)";
    private static final String INSERT_GROUP_SQL = "insert into groups (id, group_name) values (GSUSER_SEQ_GROUP.nextVal,?)";

    public GossanUserOracleDetailsManagerImpl() {
        setInsertGroupMemberSql(INSERT_GROUP_MEMBER_SQL);
        setInsertGroupSql(INSERT_GROUP_SQL);
    }

    @Override
    public void crearDominio(final DomainDTO domain) {
        getJdbcTemplate().update(DEF_DOMAINS, domain.getName());
    }
}
