package com.quiz.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Root Spring application context configuration.
 * Manages DataSource (HikariCP), JdbcTemplate, transaction manager,
 * and scans Service, DAO, and bootstrap components.
 */
@Configuration
@EnableTransactionManagement
@PropertySource(value = "classpath:db.properties", ignoreResourceNotFound = true)
@ComponentScan(basePackages = {
        "com.quiz.dao",
        "com.quiz.service",
        "com.quiz.config"
}, excludeFilters = @ComponentScan.Filter(classes = Configuration.class))
public class RootConfig {

    @Value("${db.driver:com.mysql.cj.jdbc.Driver}")
    private String dbDriver;

    @Value("${db.url:jdbc:mysql://localhost:3306/online_quiz_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true}")
    private String dbUrl;

    @Value("${db.username:root}")
    private String dbUsername;

    @Value("${db.password:}")
    private String dbPassword;

    @Value("${db.pool.maxSize:10}")
    private int maxPoolSize;

    @Value("${db.pool.minIdle:2}")
    private int minIdle;

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean(destroyMethod = "close")
    public DataSource dataSource() {
        String url = firstNonBlank(System.getenv("QUIZ_DB_URL"), System.getProperty("quiz.db.url"), dbUrl);
        String username = firstNonBlank(System.getenv("QUIZ_DB_USERNAME"), System.getProperty("quiz.db.username"), dbUsername);
        String password = firstNonBlank(System.getenv("QUIZ_DB_PASSWORD"), System.getProperty("quiz.db.password"), dbPassword);

        HikariConfig config = new HikariConfig();
        config.setDriverClassName(dbDriver);
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(maxPoolSize);
        config.setMinimumIdle(minIdle);
        config.setConnectionTimeout(10000);
        config.setPoolName("OnlineQuizHikariPool");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        return new HikariDataSource(config);
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    private String firstNonBlank(String... candidates) {
        for (String value : candidates) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
