package com.example.test.types;

import com.example.test.entity.LobCoverageEntity;
import com.example.test.entity.TypeCoverageEntity;
import com.example.test.support.AbstractIntegrationTest;
import com.example.test.support.TestDataFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.sql.Blob;
import java.sql.Clob;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypeCoverageIT extends AbstractIntegrationTest {

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(TypeCoverageEntity.class, LobCoverageEntity.class);
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("常见基础类型应可正确落库与查询")
    void shouldPersistAndLoadCommonTypes() {
        TypeCoverageEntity entity = TestDataFactory.createTypeCoverageEntity("base");

        Long entityId = inTransaction(session -> {
            session.persist(entity);
            return entity.getId();
        });

        TypeCoverageEntity loaded = inTransaction((SessionFunction<TypeCoverageEntity>) session ->
                session.find(TypeCoverageEntity.class, entityId));

        assertNotNull(loaded);
        assertEquals(entity.getPrimitiveByte(), loaded.getPrimitiveByte());
        assertEquals(entity.getSmallNumber(), loaded.getSmallNumber());
        assertEquals(entity.getIntNumber(), loaded.getIntNumber());
        assertEquals(entity.getLongNumber(), loaded.getLongNumber());
        assertEquals(entity.getFloatNumber(), loaded.getFloatNumber(), 0.0001F);
        assertEquals(entity.getDoubleNumber(), loaded.getDoubleNumber(), 0.000001D);
        assertEquals(0, entity.getPreciseAmount().compareTo(loaded.getPreciseAmount()));
        assertEquals(entity.getFixedChar(), loaded.getFixedChar());
        assertEquals(entity.getShortText(), loaded.getShortText());
        assertEquals(entity.getUnicodeText(), loaded.getUnicodeText());
        assertEquals(entity.getLargeText(), loaded.getLargeText());
        assertEquals(entity.isPrimitiveFlag(), loaded.isPrimitiveFlag());
        assertEquals(entity.getWrapperFlag(), loaded.getWrapperFlag());
        assertEquals(entity.getSqlDate(), loaded.getSqlDate());
        assertEquals(entity.getSqlTime().toLocalTime(), loaded.getSqlTime().toLocalTime());
        assertEquals(entity.getSqlTimestamp(), loaded.getSqlTimestamp());
        assertEquals(entity.getLocalDate(), loaded.getLocalDate());
        assertEquals(entity.getLocalTime(), loaded.getLocalTime());
        assertEquals(entity.getLocalDateTime(), loaded.getLocalDateTime());
        assertEquals(entity.getUuidValue(), loaded.getUuidValue());
        assertEquals(entity.getStatus(), loaded.getStatus());
        assertArrayEquals(entity.getBinaryData(), loaded.getBinaryData());
        assertNull(loaded.getNullableText());
        assertNull(loaded.getNullableAmount());
    }

    @Test
    @DisplayName("Lob 与特殊字符内容应可正确读写")
    void shouldPersistAndLoadLobContent() {
        Long entityId = inTransaction(session -> {
            LobCoverageEntity entity = new LobCoverageEntity();
            entity.setBinaryPayload("二进制内容".getBytes(StandardCharsets.UTF_8));
            Blob blob = session.getLobHelper().createBlob("blob-内容".getBytes(StandardCharsets.UTF_8));
            Clob clob = session.getLobHelper().createClob("clob-特殊字符-中英混合-'\"_%");
            entity.setBlobPayload(blob);
            entity.setClobPayload(clob);
            entity.setLongTextPayload("LONG-TEXT-".repeat(128));
            session.persist(entity);
            return entity.getId();
        });

        inTransaction(session -> {
            LobCoverageEntity loaded = session.find(LobCoverageEntity.class, entityId);
            assertNotNull(loaded);
            assertArrayEquals("二进制内容".getBytes(StandardCharsets.UTF_8), loaded.getBinaryPayload());
            try {
                assertEquals("blob-内容", new String(loaded.getBlobPayload().getBytes(1, (int) loaded.getBlobPayload().length()), StandardCharsets.UTF_8));
                assertEquals("clob-特殊字符-中英混合-'\"_%", loaded.getClobPayload().getSubString(1, (int) loaded.getClobPayload().length()));
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            assertTrue(loaded.getLongTextPayload().startsWith("LONG-TEXT-"));
            return null;
        });
    }

    @Test
    @DisplayName("非空字段为空时应触发异常")
    void shouldFailWhenRequiredColumnIsNull() {
        TypeCoverageEntity entity = TestDataFactory.createTypeCoverageEntity("null");
        entity.setShortText(null);

        assertThrows(RuntimeException.class, () -> inTransaction(session -> {
            session.persist(entity);
            session.flush();
        }));
    }
}
