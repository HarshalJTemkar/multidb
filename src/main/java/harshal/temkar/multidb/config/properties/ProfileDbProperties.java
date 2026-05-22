package harshal.temkar.multidb.config.properties;

import harshal.temkar.multidb.common.constants.AppConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly typed binding for {@code app.datasource.profile.*}. Using a
 * {@code record} keeps it immutable and zero-boilerplate.
 *
 * @param jdbcUrl         JDBC connection URL
 * @param username        DB username
 * @param password        DB password
 * @param driverClassName JDBC driver class
 * @param hibernate       JPA / Hibernate tuning options
 */
@ConfigurationProperties(prefix = AppConstants.PROFILE_PROPS_PREFIX)
public record ProfileDbProperties(
        String jdbcUrl,
        String username,
        String password,
        String driverClassName,
        HibernateProps hibernate
) {
    /** Hibernate sub-block used by both datasources. */
    public record HibernateProps(String ddlAuto, String dialect, Boolean showSql) { }
}
