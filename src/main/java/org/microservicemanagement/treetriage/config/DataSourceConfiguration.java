package org.microservicemanagement.treetriage.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

// If our Spring Webflux project has both R2DBC and JDBC connections, R2DBC connection will take higher precedence. This will make
// Spring to avoid creating the DataSource object internally. Spring Batch required JDBC and DataSource object. So, if we need to
// make JDBC work along with R2DBC connections, we have to make our custom DataSource bean which creates the datasource with Hikari
// Connection Pool which JDBC uses inherently.

@Configuration
public class DataSourceConfiguration {
    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().type(HikariDataSource.class).build();
    }
}
