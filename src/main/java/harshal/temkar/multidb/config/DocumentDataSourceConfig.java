package harshal.temkar.multidb.config;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.config.properties.DocumentDbProperties;
import jakarta.persistence.EntityManagerFactory;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Wires the <b>Document</b> persistence stack. Beans are qualified so they
 * coexist with the primary profile beans.
 */
@Configuration
@EnableJpaRepositories(
        basePackages = { AppConstants.DOCUMENT_REPO_PKG, AppConstants.INTEGRATION_REPO_PKG },
        entityManagerFactoryRef = AppConstants.DOCUMENT_EMF,
        transactionManagerRef = AppConstants.DOCUMENT_TX
)
public class DocumentDataSourceConfig {

    /** Builds the {@link DataSource} for the document DB. */
    @Bean(name = AppConstants.DOCUMENT_DS, destroyMethod = "close")
    public DataSource documentDataSource(DocumentDbProperties props) {
        return HikariDataSourceFactory.build(
                "document-hikari-pool",
                props.jdbcUrl(),
                props.username(),
                props.password(),
                props.driverClassName(),
                props.hikari());
    }

    /** Creates the JPA {@link EntityManagerFactory} for document entities. */
    @Bean(name = AppConstants.DOCUMENT_EMF)
    public LocalContainerEntityManagerFactoryBean documentEntityManagerFactory(
            @Qualifier(AppConstants.DOCUMENT_DS) DataSource dataSource,
            DocumentDbProperties props) {

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan(AppConstants.DOCUMENT_ENTITY_PKG, AppConstants.INTEGRATION_ENTITY_PKG);
        emf.setPersistenceUnitName(AppConstants.DOCUMENT_PU);
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> jpa = new HashMap<>();
        jpa.put("hibernate.hbm2ddl.auto", props.hibernate().ddlAuto());
        jpa.put("hibernate.dialect", props.hibernate().dialect());
        jpa.put("hibernate.show_sql", props.hibernate().showSql());
        emf.setJpaPropertyMap(jpa);
        return emf;
    }

    /** Transaction manager bound to the document EMF. */
    @Bean(name = AppConstants.DOCUMENT_TX)
    public PlatformTransactionManager documentTransactionManager(
            @Qualifier(AppConstants.DOCUMENT_EMF) EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
