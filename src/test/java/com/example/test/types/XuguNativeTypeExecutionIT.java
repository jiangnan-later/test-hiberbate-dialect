package com.example.test.types;

import com.example.test.support.AbstractIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguNativeTypeExecutionIT extends AbstractIntegrationTest {

    /**
     * 这里刻意排除两类系统表条目：
     * 1. NULL：系统伪类型，不作为常规列类型执行建表。
     * 2. TYPE_ID=44 空名称：用户提供清单中没有稳定类型名，无法构造确定 DDL。
     */
    private static final List<TypeCase> NAMED_EXECUTABLE_TYPES = List.of(
            new TypeCase("BOOLEAN", "BOOLEAN"),
            new TypeCase("TINYINT", "TINYINT"),
            new TypeCase("SMALLINT", "SMALLINT"),
            new TypeCase("INTEGER", "INTEGER"),
            new TypeCase("BIGINT", "BIGINT"),
            new TypeCase("NUMERIC", "NUMERIC(18,4)"),
            new TypeCase("FLOAT", "FLOAT"),
            new TypeCase("DOUBLE", "DOUBLE"),
            new TypeCase("DATE", "DATE"),
            new TypeCase("TIME", "TIME"),
            new TypeCase("TIME WITH TIME ZONE", "TIME WITH TIME ZONE"),
            new TypeCase("DATETIME", "DATETIME"),
            new TypeCase("DATETIME WITH TIME ZONE", "DATETIME WITH TIME ZONE"),
            new TypeCase("INTERVAL YEAR", "INTERVAL YEAR"),
            new TypeCase("INTERVAL YEAR TO MONTH", "INTERVAL YEAR TO MONTH"),
            new TypeCase("INTERVAL MONTH", "INTERVAL MONTH"),
            new TypeCase("INTERVAL DAY", "INTERVAL DAY"),
            new TypeCase("INTERVAL DAY TO HOUR", "INTERVAL DAY TO HOUR"),
            new TypeCase("INTERVAL HOUR", "INTERVAL HOUR"),
            new TypeCase("INTERVAL DAY TO MINUTE", "INTERVAL DAY TO MINUTE"),
            new TypeCase("INTERVAL HOUR TO MINUTE", "INTERVAL HOUR TO MINUTE"),
            new TypeCase("INTERVAL MINUTE", "INTERVAL MINUTE"),
            new TypeCase("INTERVAL DAY TO SECOND", "INTERVAL DAY TO SECOND"),
            new TypeCase("INTERVAL HOUR TO SECOND", "INTERVAL HOUR TO SECOND"),
            new TypeCase("INTERVAL MINUTE TO SECOND", "INTERVAL MINUTE TO SECOND"),
            new TypeCase("INTERVAL SECOND", "INTERVAL SECOND"),
            new TypeCase("ROWVERSION", "ROWVERSION"),
            new TypeCase("GUID", "GUID"),
            new TypeCase("CHAR", "CHAR(8)"),
            new TypeCase("CLOB", "CLOB"),
            new TypeCase("BINARY", "BINARY(32)"),
            new TypeCase("BLOB", "BLOB"),
            new TypeCase("ROWID", "ROWID"),
            new TypeCase("JSON", "JSON"),
            new TypeCase("POINT", "POINT"),
            new TypeCase("LSEG", "LSEG"),
            new TypeCase("LINE", "LINE"),
            new TypeCase("BOX", "BOX"),
            new TypeCase("PATH", "PATH"),
            new TypeCase("POLYGON", "POLYGON"),
            new TypeCase("CIRCLE", "CIRCLE"),
            new TypeCase("BIT", "BIT(8)"),
            new TypeCase("VARBIT", "VARBIT(32)"),
            new TypeCase("XML", "XML")
    );

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(Map.of("hibernate.hbm2ddl.auto", "none"));
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("xugu 已命名类型应能在数据库中实际执行建表")
    void shouldExecuteCreateTableForEachNamedType() {
        List<String> failures = new ArrayList<>();

        for (int i = 0; i < NAMED_EXECUTABLE_TYPES.size(); i++) {
            TypeCase typeCase = NAMED_EXECUTABLE_TYPES.get(i);
            String tableName = "xugu_exec_type_" + String.format("%02d", i + 1);

            try {
                dropTableIfExists(tableName);
                createProbeTable(tableName, typeCase.columnDefinition());
                assertTableCanBeSelected(tableName);
            } catch (RuntimeException ex) {
                failures.add(typeCase.label() + " -> " + ex.getMessage());
            } finally {
                dropTableIfExists(tableName);
            }
        }

        assertTrue(failures.isEmpty(), () -> "以下类型实际建表失败:\n" + String.join("\n", failures));
    }

    @Test
    @DisplayName("xugu 宽表应能实际建表并回读代表性类型")
    void shouldCreateAndRoundTripWideTypeTable() {
        String tableName = "xugu_full_type_exec_cases";

        dropTableIfExists(tableName);

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        create table xugu_full_type_exec_cases (
                            id bigint identity(1,1),
                            bool_value BOOLEAN,
                            tinyint_value TINYINT,
                            smallint_value SMALLINT,
                            integer_value INTEGER,
                            bigint_value BIGINT,
                            numeric_value NUMERIC(18,4),
                            float_value FLOAT,
                            double_value DOUBLE,
                            date_value DATE,
                            time_value TIME,
                            datetime_value DATETIME,
                            char_value CHAR(8),
                            guid_value GUID,
                            binary_value BINARY(8),
                            blob_value BLOB,
                            clob_value CLOB,
                            json_payload JSON,
                            xml_payload XML,
                            bit_value BIT(8),
                            varbit_value VARBIT(16),
                            primary key (id)
                        )
                        """);
            }
        }));

        UUID guid = UUID.randomUUID();
        byte[] binaryValue = new byte[]{1, 2, 3, 4, 5, 6, 7, 8};
        byte[] blobValue = "blob-data".getBytes();
        String clobValue = "clob-中文-content";
        String jsonValue = "{\"level\":1,\"name\":\"xugu\"}";
        String xmlValue = "<root><name>xugu</name></root>";
        LocalDate dateValue = LocalDate.of(2026, 4, 21);
        LocalTime timeValue = LocalTime.of(10, 20, 30);
        LocalDateTime datetimeValue = LocalDateTime.of(2026, 4, 21, 10, 20, 30);

        try {
            Long insertedId = inTransaction((SessionFunction<Long>) session -> session.doReturningWork(connection -> {
                try (PreparedStatement statement = connection.prepareStatement("""
                        insert into xugu_full_type_exec_cases
                        (
                            bool_value, tinyint_value, smallint_value, integer_value, bigint_value,
                            numeric_value, float_value, double_value, date_value, time_value,
                            datetime_value, char_value, guid_value, binary_value, blob_value,
                            clob_value, json_payload, xml_payload, bit_value, varbit_value
                        )
                        values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setBoolean(1, true);
                    statement.setByte(2, (byte) 12);
                    statement.setShort(3, (short) 32000);
                    statement.setInt(4, 123456789);
                    statement.setLong(5, 9876543210L);
                    statement.setBigDecimal(6, new BigDecimal("12345.6789"));
                    statement.setFloat(7, 12.5F);
                    statement.setDouble(8, 34.5678D);
                    statement.setDate(9, java.sql.Date.valueOf(dateValue));
                    statement.setTime(10, Time.valueOf(timeValue));
                    statement.setTimestamp(11, Timestamp.valueOf(datetimeValue));
                    statement.setString(12, "XUGU0001");
                    statement.setString(13, guid.toString());
                    statement.setBytes(14, binaryValue);
                    statement.setBytes(15, blobValue);
                    statement.setString(16, clobValue);
                    statement.setString(17, jsonValue);
                    statement.setString(18, xmlValue);
                    statement.setNull(19, Types.VARCHAR);
                    statement.setNull(20, Types.VARCHAR);
                    statement.executeUpdate();

                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        generatedKeys.next();
                        return generatedKeys.getLong(1);
                    }
                }
            }));

            inTransaction((SessionConsumer) session -> session.doWork(connection -> {
                try (PreparedStatement statement = connection.prepareStatement("""
                        select
                            bool_value, tinyint_value, smallint_value, integer_value, bigint_value,
                            numeric_value, float_value, double_value, date_value, time_value,
                            datetime_value, char_value, guid_value, binary_value, blob_value,
                            clob_value, json_payload, xml_payload
                        from xugu_full_type_exec_cases
                        where id = ?
                        """)) {
                    statement.setLong(1, insertedId);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        assertTrue(resultSet.next());
                        assertEquals(true, resultSet.getBoolean(1));
                        assertEquals((byte) 12, resultSet.getByte(2));
                        assertEquals((short) 32000, resultSet.getShort(3));
                        assertEquals(123456789, resultSet.getInt(4));
                        assertEquals(9876543210L, resultSet.getLong(5));
                        assertEquals(0, new BigDecimal("12345.6789").compareTo(resultSet.getBigDecimal(6)));
                        assertEquals(12.5F, resultSet.getFloat(7), 0.0001F);
                        assertEquals(34.5678D, resultSet.getDouble(8), 0.000001D);
                        assertEquals(java.sql.Date.valueOf(dateValue), resultSet.getDate(9));
                        assertEquals(timeValue, resultSet.getTime(10).toLocalTime());
                        assertEquals(Timestamp.valueOf(datetimeValue), resultSet.getTimestamp(11));
                        assertEquals("XUGU0001", resultSet.getString(12).trim());
                        assertEquals(normalizeGuid(guid.toString()), normalizeGuid(resultSet.getString(13)));
                        assertArrayEquals(binaryValue, resultSet.getBytes(14));
                        assertArrayEquals(blobValue, resultSet.getBytes(15));
                        assertEquals(clobValue, resultSet.getString(16));
                        String loadedJson = resultSet.getString(17);
                        assertTrue(loadedJson.contains("\"name\""));
                        assertTrue(loadedJson.contains("\"xugu\""));
                        assertTrue(loadedJson.contains("\"level\""));
                        assertTrue(loadedJson.contains("1"));
                        assertEquals(xmlValue, resultSet.getString(18));
                    }
                }
            }));
        } finally {
            dropTableIfExists(tableName);
        }
    }

    private void createProbeTable(String tableName, String columnDefinition) {
        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("create table " + tableName + " (id bigint identity(1,1), payload " + columnDefinition + ", primary key (id))");
            } catch (SQLException ex) {
                throw new RuntimeException("创建表失败: " + tableName + " [" + columnDefinition + "]", ex);
            }
        }));
    }

    private void assertTableCanBeSelected(String tableName) {
        int count = inTransaction((SessionFunction<Integer>) session -> session.doReturningWork(connection -> {
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("select count(*) from " + tableName)) {
                resultSet.next();
                return resultSet.getInt(1);
            } catch (SQLException ex) {
                throw new RuntimeException("探测表失败: " + tableName, ex);
            }
        }));

        assertEquals(0, count);
    }

    private void dropTableIfExists(String tableName) {
        if (sessionFactory == null) {
            return;
        }

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("drop table if exists " + tableName);
            } catch (SQLException ex) {
                throw new RuntimeException("清理表失败: " + tableName, ex);
            }
        }));
    }

    private record TypeCase(String label, String columnDefinition) {
    }

    private String normalizeGuid(String guidValue) {
        return guidValue.replace("-", "").toUpperCase();
    }
}
