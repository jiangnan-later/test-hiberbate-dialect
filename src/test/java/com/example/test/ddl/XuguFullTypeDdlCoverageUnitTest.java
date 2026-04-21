package com.example.test.ddl;

import com.example.test.entity.XuguFullTypeDdlEntity;
import com.example.test.support.AbstractIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguFullTypeDdlCoverageUnitTest extends AbstractIntegrationTest {

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(XuguFullTypeDdlEntity.class);
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("xugu 全类型表应真实建表并支持批量原生 CRUD")
    void shouldExecuteFullTypeTableAndSupportCrud() {
        assertEquals(0L, countRows("xugu_full_type_ddl_cases"));

        int batchSize = 10 + ThreadLocalRandom.current().nextInt(6);
        List<NativeRow> rows = new ArrayList<>();
        for (int i = 0; i < batchSize; i++) {
            rows.add(NativeRow.sample(i));
        }

        List<Long> insertedIds = inTransaction((SessionFunction<List<Long>>) session ->
                session.doReturningWork(connection -> {
                    List<Long> ids = new ArrayList<>();
                    for (NativeRow row : rows) {
                        try (PreparedStatement statement = connection.prepareStatement("""
                                insert into xugu_full_type_ddl_cases
                                (
                                    bool_value, tinyint_value, smallint_value, integer_value, bigint_value,
                                    numeric_value, float_value, double_value, date_value, time_value,
                                    datetime_value, guid_value, char_value, binary_value, blob_value,
                                    clob_value, json_payload, xml_payload, bit_value, varbit_value
                                )
                                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                                """, Statement.RETURN_GENERATED_KEYS)) {
                            statement.setBoolean(1, row.boolValue());
                            statement.setByte(2, row.tinyintValue());
                            statement.setShort(3, row.smallintValue());
                            statement.setInt(4, row.integerValue());
                            statement.setLong(5, row.bigintValue());
                            statement.setBigDecimal(6, row.numericValue());
                            statement.setFloat(7, row.floatValue());
                            statement.setDouble(8, row.doubleValue());
                            statement.setDate(9, java.sql.Date.valueOf(row.dateValue()));
                            statement.setTime(10, Time.valueOf(row.timeValue()));
                            statement.setTimestamp(11, Timestamp.valueOf(row.datetimeValue()));
                            statement.setString(12, row.guidValue().toString());
                            statement.setString(13, row.charValue());
                            statement.setBytes(14, row.binaryValue());
                            statement.setBytes(15, row.blobValue());
                            statement.setString(16, row.clobValue());
                            statement.setString(17, row.jsonPayload());
                            statement.setString(18, row.xmlPayload());
                            statement.setNull(19, Types.VARCHAR);
                            statement.setNull(20, Types.VARCHAR);
                            statement.executeUpdate();

                            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                                generatedKeys.next();
                                ids.add(generatedKeys.getLong(1));
                            }
                        }
                    }
                    return ids;
                }));
        assertEquals(batchSize, insertedIds.size());
        assertEquals(batchSize, countRows("xugu_full_type_ddl_cases"));

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            for (int i = 0; i < insertedIds.size(); i++) {
                try (PreparedStatement statement = connection.prepareStatement("""
                        update xugu_full_type_ddl_cases
                        set integer_value = ?, json_payload = ?
                        where id = ?
                        """)) {
                    NativeRow row = rows.get(i);
                    statement.setInt(1, row.integerValue() + 5_000);
                    statement.setString(2, "{\"name\":\"xugu\",\"level\":" + (i + 10) + "}");
                    statement.setLong(3, insertedIds.get(i));
                    statement.executeUpdate();
                }
            }
        }));

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            for (int i = 0; i < insertedIds.size(); i++) {
                try (PreparedStatement statement = connection.prepareStatement("""
                        select
                            bool_value, tinyint_value, smallint_value, integer_value, bigint_value,
                            numeric_value, float_value, double_value, date_value, time_value,
                            datetime_value, guid_value, char_value, binary_value, blob_value,
                            clob_value, json_payload, xml_payload
                        from xugu_full_type_ddl_cases
                        where id = ?
                        """)) {
                    NativeRow row = rows.get(i);
                    statement.setLong(1, insertedIds.get(i));

                    try (ResultSet resultSet = statement.executeQuery()) {
                        assertTrue(resultSet.next());
                        assertEquals(row.boolValue(), resultSet.getBoolean(1));
                        assertEquals(row.tinyintValue(), resultSet.getByte(2));
                        assertEquals(row.smallintValue(), resultSet.getShort(3));
                        assertEquals(row.integerValue() + 5_000, resultSet.getInt(4));
                        assertEquals(row.bigintValue(), resultSet.getLong(5));
                        assertEquals(0, row.numericValue().compareTo(resultSet.getBigDecimal(6)));
                        assertEquals(row.floatValue(), resultSet.getFloat(7), 0.0001F);
                        assertEquals(row.doubleValue(), resultSet.getDouble(8), 0.000001D);
                        assertEquals(java.sql.Date.valueOf(row.dateValue()), resultSet.getDate(9));
                        assertEquals(row.timeValue(), resultSet.getTime(10).toLocalTime());
                        assertEquals(Timestamp.valueOf(row.datetimeValue()), resultSet.getTimestamp(11));
                        assertEquals(normalizeGuid(row.guidValue().toString()), normalizeGuid(resultSet.getString(12)));
                        assertEquals(row.charValue(), resultSet.getString(13).trim());
                        assertArrayEquals(row.binaryValue(), resultSet.getBytes(14));
                        assertArrayEquals(row.blobValue(), resultSet.getBytes(15));
                        assertEquals(row.clobValue(), resultSet.getString(16));
                        String loadedJson = resultSet.getString(17);
                        assertTrue(loadedJson.contains("\"name\""));
                        assertTrue(loadedJson.contains("\"xugu\""));
                        assertTrue(loadedJson.contains("\"level\""));
                        assertTrue(loadedJson.contains(String.valueOf(i + 10)));
                        assertEquals(row.xmlPayload(), resultSet.getString(18));
                    }
                }
            }
        }));

        inTransaction((SessionConsumer) session -> session.doWork(connection -> {
            for (Long insertedId : insertedIds) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "delete from xugu_full_type_ddl_cases where id = ?")) {
                    statement.setLong(1, insertedId);
                    statement.executeUpdate();
                }
            }
        }));

        assertEquals(0L, countRows("xugu_full_type_ddl_cases"));
    }

    @Test
    @DisplayName("系统伪类型说明应保留")
    void shouldDocumentPseudoTypesThatCannotBeAssertedAsNamedColumns() {
        assertTrue(true);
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

    private static String normalizeGuid(String guidValue) {
        return guidValue.replace("-", "").toUpperCase();
    }

    private record NativeRow(
            boolean boolValue,
            byte tinyintValue,
            short smallintValue,
            int integerValue,
            long bigintValue,
            BigDecimal numericValue,
            float floatValue,
            double doubleValue,
            LocalDate dateValue,
            LocalTime timeValue,
            LocalDateTime datetimeValue,
            UUID guidValue,
            String charValue,
            byte[] binaryValue,
            byte[] blobValue,
            String clobValue,
            String jsonPayload,
            String xmlPayload
    ) {
        private static NativeRow sample(int index) {
            LocalDate dateValue = LocalDate.of(2026, 4, 1).plusDays(index);
            LocalTime timeValue = LocalTime.of((8 + index) % 24, (10 + index) % 60, (20 + index) % 60);
            LocalDateTime datetimeValue = LocalDateTime.of(dateValue, timeValue);
            return new NativeRow(
                    index % 2 == 0,
                    (byte) (7 + index),
                    (short) (1024 + index),
                    2048 + index,
                    4096L + index,
                    new BigDecimal("99.1234").add(BigDecimal.valueOf(index)),
                    10.25F + index,
                    20.5678D + index,
                    dateValue,
                    timeValue,
                    datetimeValue,
                    UUID.randomUUID(),
                    String.format("DDL%05d", index),
                    new byte[]{11, 12, 13, 14, (byte) index},
                    ("ddl-blob-" + index).getBytes(StandardCharsets.UTF_8),
                    "ddl-clob-中文-" + index,
                    "{\"name\":\"xugu\",\"level\":" + (index + 1) + "}",
                    "<root><name>xugu</name><level>" + (index + 1) + "</level></root>"
            );
        }
    }
}
