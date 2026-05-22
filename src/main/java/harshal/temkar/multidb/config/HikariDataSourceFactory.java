package harshal.temkar.multidb.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import harshal.temkar.multidb.config.properties.ProfileDbProperties.HikariProps;
import java.util.Optional;

/**
 * Centralised factory that turns a raw set of credentials plus a
 * {@link HikariProps} block into a production-grade {@link HikariDataSource}.
 *
 * <p>Keeping this logic in one place guarantees both the profile and the
 * document datasources are tuned identically (pool sizing, leak detection,
 * MySQL-specific driver flags) and removes copy-pasted Hikari setup from
 * each {@code *DataSourceConfig}.</p>
 */
public final class HikariDataSourceFactory {

    // ---- defaults applied when a property is not supplied -------------------
    private static final int  DEFAULT_MAX_POOL_SIZE      = 10;
    private static final int  DEFAULT_MIN_IDLE           = 2;
    private static final long DEFAULT_CONNECTION_TIMEOUT = 30_000L;   // 30 s
    private static final long DEFAULT_IDLE_TIMEOUT       = 600_000L;  // 10 m
    private static final long DEFAULT_MAX_LIFETIME       = 1_800_000L;// 30 m
    private static final long DEFAULT_KEEPALIVE          = 0L;        // disabled
    private static final long DEFAULT_LEAK_DETECTION     = 0L;        // disabled
    private static final boolean DEFAULT_AUTO_COMMIT     = true;

    private HikariDataSourceFactory() {
        // utility class
    }

    /**
     * Build a fully configured {@link HikariDataSource}.
     *
     * @param fallbackPoolName pool name used when {@code props.poolName()} is null
     * @param jdbcUrl          JDBC URL
     * @param username         DB user
     * @param password         DB password
     * @param driverClassName  JDBC driver FQN
     * @param props            optional Hikari overrides (may be {@code null})
     * @return a started, production-ready Hikari datasource
     */
    public static HikariDataSource build(
            String fallbackPoolName,
            String jdbcUrl,
            String username,
            String password,
            String driverClassName,
            HikariProps props) {

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(jdbcUrl);
        cfg.setUsername(username);
        cfg.setPassword(password);
        cfg.setDriverClassName(driverClassName);

        cfg.setPoolName(orDefault(props == null ? null : props.poolName(), fallbackPoolName));
        cfg.setMaximumPoolSize(orDefault(props == null ? null : props.maximumPoolSize(), DEFAULT_MAX_POOL_SIZE));
        cfg.setMinimumIdle(orDefault(props == null ? null : props.minimumIdle(), DEFAULT_MIN_IDLE));
        cfg.setConnectionTimeout(orDefault(props == null ? null : props.connectionTimeoutMs(), DEFAULT_CONNECTION_TIMEOUT));
        cfg.setIdleTimeout(orDefault(props == null ? null : props.idleTimeoutMs(), DEFAULT_IDLE_TIMEOUT));
        cfg.setMaxLifetime(orDefault(props == null ? null : props.maxLifetimeMs(), DEFAULT_MAX_LIFETIME));
        cfg.setKeepaliveTime(orDefault(props == null ? null : props.keepaliveTimeMs(), DEFAULT_KEEPALIVE));
        cfg.setLeakDetectionThreshold(orDefault(props == null ? null : props.leakDetectionThresholdMs(), DEFAULT_LEAK_DETECTION));
        cfg.setAutoCommit(orDefault(props == null ? null : props.autoCommit(), DEFAULT_AUTO_COMMIT));

        // MySQL / JDBC driver-side performance flags - safe no-ops on other drivers.
        cfg.addDataSourceProperty("cachePrepStmts",        "true");
        cfg.addDataSourceProperty("prepStmtCacheSize",     "250");
        cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        cfg.addDataSourceProperty("useServerPrepStmts",    "true");
        cfg.addDataSourceProperty("useLocalSessionState",  "true");
        cfg.addDataSourceProperty("rewriteBatchedStatements", "true");
        cfg.addDataSourceProperty("cacheResultSetMetadata", "true");
        cfg.addDataSourceProperty("cacheServerConfiguration", "true");
        cfg.addDataSourceProperty("elideSetAutoCommits",   "true");
        cfg.addDataSourceProperty("maintainTimeStats",     "false");

        return new HikariDataSource(cfg);
    }

    private static <T> T orDefault(T value, T fallback) {
        return Optional.ofNullable(value).orElse(fallback);
    }
}
