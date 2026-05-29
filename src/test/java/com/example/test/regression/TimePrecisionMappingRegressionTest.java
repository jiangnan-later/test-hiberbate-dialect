package com.example.test.regression;

import com.example.test.support.SessionFactoryBuilderSupport;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.mapping.PersistentClass;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Time;
import java.time.LocalTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TimePrecisionMappingRegressionTest {

    @Test
    @DisplayName("V7 默认 Time 映射应生成虚谷可接受的 time(0)")
    void shouldMapDefaultTimePrecisionToZeroInV7() {
        StandardServiceRegistry registry = SessionFactoryBuilderSupport.buildRegistry(null, Map.of());
        try {
            Metadata metadata = SessionFactoryBuilderSupport.buildMetadata(registry, DefaultTimePrecisionEntity.class);
            PersistentClass entityBinding = metadata.getEntityBinding(DefaultTimePrecisionEntity.class.getName());
            assertNotNull(entityBinding);

            org.hibernate.mapping.Table table = entityBinding.getTable();
            assertEquals("time(0)", getColumnSqlType(table, metadata, "sql_time_value"));
            assertEquals("time(0)", getColumnSqlType(table, metadata, "local_time_value"));

            assertDoesNotThrow(() -> {
                try (SessionFactory sessionFactory = metadata.getSessionFactoryBuilder().build()) {
                    // 建表成功即可说明 V7 默认 time(0) 能被虚谷接受。
                }
            });
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    private static String getColumnSqlType(org.hibernate.mapping.Table table, Metadata metadata, String columnName) {
        org.hibernate.mapping.Column column = table.getColumn(new org.hibernate.mapping.Column(columnName));
        assertNotNull(column);
        return column.getSqlType(metadata);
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

