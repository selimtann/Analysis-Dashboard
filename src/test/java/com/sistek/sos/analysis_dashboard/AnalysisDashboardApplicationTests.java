package com.sistek.sos.analysis_dashboard;

import com.sistek.sos.analysis_dashboard.support.AbstractPostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class AnalysisDashboardApplicationTests
        extends AbstractPostgresIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoadsAgainstRealPostgreSql()
            throws SQLException {

        try (Connection connection =
                     dataSource.getConnection()) {

            assertThat(
                    connection
                            .getMetaData()
                            .getDatabaseProductName()
            ).isEqualTo("PostgreSQL");
        }
    }

    @Test
    void testSchemaCreatesRequiredApplicationTables() {
        Integer tableCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_name IN (
                      'app_user',
                      'security_log',
                      'line_info',
                      'line_log',
                      'plc_info',
                      'plc_log',
                      'barcode_data'
                  )
                """,
                Integer.class
        );

        assertThat(tableCount)
                .isEqualTo(7);
    }
}
