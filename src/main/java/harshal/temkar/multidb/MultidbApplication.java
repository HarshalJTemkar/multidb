package harshal.temkar.multidb;

import harshal.temkar.multidb.config.properties.DocumentDbProperties;
import harshal.temkar.multidb.config.properties.ProfileDbProperties;
import harshal.temkar.multidb.integration.properties.IntegrationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Application entry-point. Spring Boot's default auto-configured single
 * {@code DataSource} is disabled because we wire two of them manually in
 * {@code ProfileDataSourceConfig} and {@code DocumentDataSourceConfig}.
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class })
@EnableConfigurationProperties({ ProfileDbProperties.class, DocumentDbProperties.class })
@EnableFeignClients(basePackages = "harshal.temkar.multidb.integration.client")
public class MultidbApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultidbApplication.class, args);
    }
}