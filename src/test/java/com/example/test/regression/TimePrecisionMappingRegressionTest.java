package com.example.test.regression;

import com.example.test.support.SessionFactoryBuilderSupport;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.SessionFactory;
import org.hibernate.tool.schema.spi.SchemaManagementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Time;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimePrecisionMappingRegressionTest {

    @Test
    @DisplayName("默认 Time 映射当前会生成虚谷不接受的 time(6)")
    void shouldCharacterizeUnsupportedDefaultTimePrecision() {
        SchemaManagementException exception = assertThrows(
                SchemaManagementException.class,
                () -> {
                    SessionFactory sessionFactory = SessionFactoryBuilderSupport.buildSessionFactory(
                            null,
                            Map.of(),
                            DefaultTimePrecisionEntity.class
                    );
                    sessionFactory.close();
                }
        );

        String message = exception.getMessage().toLowerCase(Locale.ROOT);
        assertTrue(message.contains("time(6)"));
        assertTrue(message.contains("最大标度为3") || message.contains("e2051"));
    }

    @Entity
    @Table(name = "default_time_precision_cases")
    static class DefaultTimePrecisionEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "sql_time_value")
        private Time sqlTimeValue;

        @Column(name = "local_time_value")
        private LocalTime localTimeValue;
    }
}
