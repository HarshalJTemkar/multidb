package harshal.temkar.multidb.config;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.config.properties.ProfileDbProperties;
import jakarta.persistence.EntityManagerFactory;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Wires the <b>Profile</b> persistence stack: {@link DataSource},
 * {@link EntityManagerFactory} and {@link PlatformTransactionManager}.
 *
 * <p>Marked {@code @Primary} so any unqualified injection in the application
 * (e.g. by Spring internals) resolves to the profile DB.</p>
 */
@Configuration
@EnableJpaRepositories(
        basePackages = AppConstants.PROFILE_REPO_PKG,
        entityManagerFactoryRef = AppConstants.PROFILE_EMF,
        transactionManagerRef = AppConstants.PROFILE_TX
)
public class ProfileDataSourceConfig {

    /** Builds the HikariCP-backed {@link DataSource} for the profile DB. */
    @Primary
    @Bean(name = AppConstants.PROFILE_DS)
    public DataSource profileDataSource(ProfileDbProperties props) {
        return DataSourceBuilder.create()
                .url(props.jdbcUrl())
                .username(props.username())
                .password(props.password())
                .driverClassName(props.driverClassName())
                .build();
    }

    /** Creates the JPA {@link EntityManagerFactory} for the profile entities. */
    @Primary
    @Bean(name = AppConstants.PROFILE_EMF)
    public LocalContainerEntityManagerFactoryBean profileEntityManagerFactory(
            @Qualifier(AppConstants.PROFILE_DS) DataSource dataSource,
            ProfileDbProperties props) {

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan(AppConstants.PROFILE_ENTITY_PKG);
        emf.setPersistenceUnitName(AppConstants.PROFILE_PU);
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> jpa = new HashMap<>();
        jpa.put("hibernate.hbm2ddl.auto", props.hibernate().ddlAuto());
        jpa.put("hibernate.dialect", props.hibernate().dialect());
        jpa.put("hibernate.show_sql", props.hibernate().showSql());
        emf.setJpaPropertyMap(jpa);
        return emf;
    }

    /** Transaction manager bound to the profile EMF. */
    @Primary
    @Bean(name = AppConstants.PROFILE_TX)
    public PlatformTransactionManager profileTransactionManager(
            @Qualifier(AppConstants.PROFILE_EMF) EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
