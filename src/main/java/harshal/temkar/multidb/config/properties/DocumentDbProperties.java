package harshal.temkar.multidb.config.properties;

import harshal.temkar.multidb.common.constants.AppConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly typed binding for {@code app.datasource.document.*}.
 */
@ConfigurationProperties(prefix = AppConstants.DOCUMENT_PROPS_PREFIX)
public record DocumentDbProperties(
        String jdbcUrl,
        String username,
        String password,
        String driverClassName,
        ProfileDbProperties.HibernateProps hibernate,
        ProfileDbProperties.HikariProps hikari
) { }