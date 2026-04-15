package com.example.test.mapping;

import com.example.test.entity.ReservedKeywordEntity;
import com.example.test.support.AbstractIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservedKeywordMappingIT extends AbstractIntegrationTest {

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(ReservedKeywordEntity.class);
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("保留字表名和列名应可通过 Hibernate 正常读写")
    void shouldPersistAndLoadReservedKeywordEntity() {
        ReservedKeywordEntity entity = new ReservedKeywordEntity();
        entity.setGroup("dialect-group");
        entity.setValue("dialect-value");

        Long entityId = inTransaction(session -> {
            session.persist(entity);
            return entity.getId();
        });

        clearCapturedSql();

        ReservedKeywordEntity loaded = inTransaction((SessionFunction<ReservedKeywordEntity>) session ->
                session.find(ReservedKeywordEntity.class, entityId));

        assertNotNull(loaded);
        assertEquals("dialect-group", loaded.getGroup());
        assertEquals("dialect-value", loaded.getValue());

        String sql = sqlCaptureInspector.findLastSqlContaining(" from `order` ");
        assertNotNull(sql);
        String normalizedSql = normalizeSql(sql);
        assertTrue(normalizedSql.contains("`order`"));
        assertTrue(normalizedSql.contains("`group`"));
        assertTrue(normalizedSql.contains("`value`"));
    }
}
