package com.sistek.sos.analysis_dashboard;

import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractIntegrationTest {

    // Tum integration testlerinin gercek PostgreSQL davranisini ortak bir Testcontainers veritabaniyla sinamasini saglar.
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("analysis_dashboard_test")
                    .withUsername("test")
                    .withPassword("test");

    static {
        postgres.start();
    }

    // Container'in dinamik baglanti bilgilerini Spring test ApplicationContext'ine datasource olarak aktarir.
    @DynamicPropertySource
    static void registerPostgresProperties(
            DynamicPropertyRegistry registry
    ) {
        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                postgres::getUsername
        );

        registry.add(
                "spring.datasource.password",
                postgres::getPassword
        );

        registry.add(
                "spring.datasource.driver-class-name",
                postgres::getDriverClassName
        );
    }
}
