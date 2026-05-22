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
        HibernateProps hibernate,
        HikariProps hikari
) {
    /** Hibernate sub-block used by both datasources. */
    public record HibernateProps(String ddlAuto, String dialect, Boolean showSql) { }

    /**
     * HikariCP tuning sub-block. All fields are boxed so we can detect a
     * missing value and fall back to a sane default in the config class.
     *
     * @param poolName              human-readable pool name (appears in logs / JMX)
     * @param maximumPoolSize       max connections HikariCP will keep open
     * @param minimumIdle           floor of idle connections to retain
     * @param connectionTimeoutMs   max wait before a borrow throws (ms)
     * @param idleTimeoutMs         idle connection eviction threshold (ms)
     * @param maxLifetimeMs         hard cap on a connection's age (ms)
     * @param keepaliveTimeMs       keep-alive ping interval (ms), 0 = disabled
     * @param leakDetectionThresholdMs warn if connection held longer than this (ms), 0 = disabled
     * @param autoCommit            whether to auto-commit by default
     */
    public record HikariProps(
            String poolName,
            Integer maximumPoolSize,
            Integer minimumIdle,
            Long connectionTimeoutMs,
            Long idleTimeoutMs,
            Long maxLifetimeMs,
            Long keepaliveTimeMs,
            Long leakDetectionThresholdMs,
            Boolean autoCommit
    ) { }
}