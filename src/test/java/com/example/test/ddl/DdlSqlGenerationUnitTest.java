package com.example.test.ddl;

import com.example.test.entity.IdentityGeneratedEntity;
import com.example.test.entity.LobCoverageEntity;
import com.example.test.entity.SequenceGeneratedEntity;
import com.example.test.entity.TableGeneratedEntity;
import com.example.test.entity.TypeCoverageEntity;
import com.example.test.entity.TypeStatus;
import com.example.test.support.AbstractIntegrationTest;
import com.example.test.support.TestDataFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DdlSqlGenerationUnitTest extends AbstractIntegrationTest {

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(
                Map.of("hibernate.hbm2ddl.halt_on_error", "false"),
                TypeCoverageEntity.class,
                LobCoverageEntity.class,
                IdentityGeneratedEntity.class,
                SequenceGeneratedEntity.class,
                TableGeneratedEntity.class
        );
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("建表应在数据库中真实执行并支持批量 CRUD")
    void shouldExecuteSchemaAndSupportCrud() {
        assertTableExists("type_coverage_cases");
        assertTableExists("lob_coverage_cases");
        assertTableExists("identity_generated_cases");
        assertTableExists("sequence_generated_cases");
        assertTableExists("table_generated_cases");
        assertTableExists("xugu_table_generator");

        int typeBatchSize = 12 + ThreadLocalRandom.current().nextInt(8);
        List<Long> typeIds = inTransaction(session -> {
            List<Long> ids = new ArrayList<>();
            for (int i = 0; i < typeBatchSize; i++) {
                TypeCoverageEntity entity = TestDataFactory.createTypeCoverageEntity("ddl-" + i);
                session.persist(entity);
                ids.add(entity.getId());
            }
            return ids;
        });
        assertEquals(typeBatchSize, typeIds.size());
        assertEquals(typeBatchSize, countRows("type_coverage_cases"));

        inTransaction(session -> {
            for (int i = 0; i < typeIds.size(); i++) {
                TypeCoverageEntity loaded = session.find(TypeCoverageEntity.class, typeIds.get(i));
                loaded.setShortText("类型覆盖-ddl-updated-" + i);
                loaded.setStatus(i % 2 == 0 ? TypeStatus.INACTIVE : TypeStatus.ACTIVE);
            }
            return null;
        });

        List<TypeCoverageEntity> updatedTypes = inTransaction((SessionFunction<List<TypeCoverageEntity>>) session -> {
            List<TypeCoverageEntity> loaded = new ArrayList<>();
            for (Long typeId : typeIds) {
                loaded.add(session.find(TypeCoverageEntity.class, typeId));
            }
            return loaded;
        });
        assertEquals(typeBatchSize, updatedTypes.size());
        for (int i = 0; i < updatedTypes.size(); i++) {
            TypeCoverageEntity updatedType = updatedTypes.get(i);
            assertEquals("类型覆盖-ddl-updated-" + i, updatedType.getShortText());
            assertEquals(i % 2 == 0 ? TypeStatus.INACTIVE : TypeStatus.ACTIVE, updatedType.getStatus());
        }

        int generatorBatchSize = 6 + ThreadLocalRandom.current().nextInt(5);
        List<Long> identityIds = inTransaction(session -> {
            List<Long> ids = new ArrayList<>();
            for (int i = 0; i < generatorBatchSize; i++) {
                IdentityGeneratedEntity entity = new IdentityGeneratedEntity();
                entity.setName("identity-case-" + i);
                session.persist(entity);
                ids.add(entity.getId());
            }
            return ids;
        });
        assertEquals(generatorBatchSize, identityIds.size());
        assertTrue(identityIds.stream().allMatch(id -> id != null && id > 0));

        List<Long> sequenceIds = inTransaction(session -> {
            List<Long> ids = new ArrayList<>();
            for (int i = 0; i < generatorBatchSize; i++) {
                SequenceGeneratedEntity entity = new SequenceGeneratedEntity();
                entity.setName("sequence-case-" + i);
                session.persist(entity);
                ids.add(entity.getId());
            }
            return ids;
        });
        assertEquals(generatorBatchSize, sequenceIds.size());
        assertTrue(sequenceIds.stream().allMatch(id -> id != null && id > 0));

        List<Long> tableIds = inTransaction(session -> {
            List<Long> ids = new ArrayList<>();
            for (int i = 0; i < generatorBatchSize; i++) {
                TableGeneratedEntity entity = new TableGeneratedEntity();
                entity.setName("table-case-" + i);
                session.persist(entity);
                ids.add(entity.getId());
            }
            return ids;
        });
        assertEquals(generatorBatchSize, tableIds.size());
        assertTrue(tableIds.stream().allMatch(id -> id != null && id > 0));

        int generatorRows = inTransaction((SessionFunction<Integer>) session ->
                session.doReturningWork(connection -> {
                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery(
                                 "select count(*) from xugu_table_generator where generator_name = 'table_generated_cases'")) {
                        resultSet.next();
                        return resultSet.getInt(1);
                    }
                }));
        assertTrue(generatorRows > 0);
        assertEquals(generatorBatchSize, countRows("identity_generated_cases"));
        assertEquals(generatorBatchSize, countRows("sequence_generated_cases"));
        assertEquals(generatorBatchSize, countRows("table_generated_cases"));

        inTransaction(session -> {
            for (Long identityId : identityIds) {
                session.remove(session.find(IdentityGeneratedEntity.class, identityId));
            }
            for (Long sequenceId : sequenceIds) {
                session.remove(session.find(SequenceGeneratedEntity.class, sequenceId));
            }
            for (Long tableId : tableIds) {
                session.remove(session.find(TableGeneratedEntity.class, tableId));
            }
            for (Long typeId : typeIds) {
                session.remove(session.find(TypeCoverageEntity.class, typeId));
            }
            return null;
        });

        assertEquals(0L, countRows("identity_generated_cases"));
        assertEquals(0L, countRows("sequence_generated_cases"));
        assertEquals(0L, countRows("table_generated_cases"));
        assertEquals(0L, countRows("type_coverage_cases"));
    }

    @Test
    @DisplayName("保留字表与列应真实落库并支持批量 CRUD")
    void shouldPersistReservedKeywordTableWithQuotedNames() {
        int batchSize = 8 + ThreadLocalRandom.current().nextInt(5);
        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        create table if not exists `order` (
                            `id` bigint identity(1,1) primary key,
                            `group` varchar(64) not null,
                            `value` varchar(128)
                        )
                        """);
            }
        }));

        List<Long> entityIds = inTransaction((SessionFunction<List<Long>>) session ->
                session.doReturningWork(connection -> {
                    List<Long> ids = new ArrayList<>();
                    for (int i = 0; i < batchSize; i++) {
                        try (java.sql.PreparedStatement statement = connection.prepareStatement("""
                                insert into `order` (`group`, `value`)
                                values (?, ?)
                                """)) {
                            statement.setString(1, "ddl-group-" + i);
                            statement.setString(2, "ddl-value-" + i);
                            statement.executeUpdate();
                        }
                    }

                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery("""
                                 select `id`
                                 from `order`
                                 order by `id`
                                 """)) {
                        while (resultSet.next()) {
                            ids.add(resultSet.getLong(1));
                        }
                    }
                    return ids;
                }));
        assertEquals(batchSize, entityIds.size());
        assertEquals(batchSize, countRows("`order`"));

        List<String> loadedValues = inTransaction((SessionFunction<List<String>>) session ->
                session.doReturningWork(connection -> {
                    List<String> values = new ArrayList<>();
                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery("""
                                 select `group`, `value`
                                 from `order`
                                 order by `id`
                                 """)) {
                        while (resultSet.next()) {
                            values.add(resultSet.getString(1) + "|" + resultSet.getString(2));
                        }
                    }
                    return values;
                }));
        assertEquals(batchSize, loadedValues.size());
        for (int i = 0; i < loadedValues.size(); i++) {
            assertEquals("ddl-group-" + i + "|ddl-value-" + i, loadedValues.get(i));
        }

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            for (int i = 0; i < entityIds.size(); i++) {
                try (java.sql.PreparedStatement statement = connection.prepareStatement("""
                        update `order`
                        set `value` = ?
                        where `id` = ?
                        """)) {
                    statement.setString(1, "ddl-value-updated-" + i);
                    statement.setLong(2, entityIds.get(i));
                    statement.executeUpdate();
                }
            }
        }));

        List<String> updatedValues = inTransaction((SessionFunction<List<String>>) session ->
                session.doReturningWork(connection -> {
                    List<String> values = new ArrayList<>();
                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery("""
                                 select `value`
                                 from `order`
                                 order by `id`
                                 """)) {
                        while (resultSet.next()) {
                            values.add(resultSet.getString(1));
                        }
                    }
                    return values;
                }));
        for (int i = 0; i < updatedValues.size(); i++) {
            assertEquals("ddl-value-updated-" + i, updatedValues.get(i));
        }

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            for (Long entityId : entityIds) {
                try (java.sql.PreparedStatement statement = connection.prepareStatement("""
                        delete from `order`
                        where `id` = ?
                        """)) {
                    statement.setLong(1, entityId);
                    statement.executeUpdate();
                }
            }
        }));
        assertEquals(0L, countRows("`order`"));

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("drop table if exists `order`");
            }
        }));
    }

    private void assertTableExists(String tableName) {
        long count = countRows(tableName);
        assertTrue(count >= 0);
    }

    private long countRows(String tableName) {
        return inTransaction((SessionFunction<Long>) session ->
                session.doReturningWork(connection -> {
                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery("select count(*) from " + tableName)) {
                        resultSet.next();
                        return resultSet.getLong(1);
                    }
                }));
    }
}
