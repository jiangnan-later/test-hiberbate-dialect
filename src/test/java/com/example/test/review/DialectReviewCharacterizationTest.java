package com.example.test.review;

import com.example.test.support.SchemaSqlCollector;
import com.example.test.support.SessionFactoryBuilderSupport;
import com.xugu.dialect.XuguDialect;
import com.xugu.dialect.identity.XuguIdentityColumnSupport;
import com.xugu.dialect.pagination.XuguLimitHandler;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import org.hibernate.LockOptions;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.RowLockStrategy;
import org.hibernate.query.spi.Limit;
import org.hibernate.query.spi.QueryOptions;
import org.hibernate.type.SqlTypes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Types;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialectReviewCharacterizationTest {

    private static final String XUGU_DIALECT = XuguDialect.class.getName();

    @Test
    @DisplayName("review: characterize ddl type mappings")
    void shouldCharacterizeReviewedDdlTypeMappings() {
        List<String> commands = SchemaSqlCollector.collectCreateCommands(
                SessionFactoryBuilderSupport.createSettings(XUGU_DIALECT),
                ReviewTypeMappingEntity.class
        );
        String ddl = normalize(String.join("\n", commands));

        assertAll(
                () -> assertTrue(ddl.contains("create table review_type_mapping"), ddl),
                () -> assertTrue(ddl.contains("active bit"), ddl),
                () -> assertTrue(ddl.contains("binary_payload binary"), ddl),
                () -> assertTrue(ddl.contains("national_text varchar(255) character set utf8mb4"), ddl),
                () -> assertTrue(ddl.contains("uuid_value binary(16)"), ddl),
                () -> assertTrue(ddl.contains("json_payload json"), ddl),
                () -> assertFalse(ddl.contains("binary_payload varbinary"), ddl)
        );
    }

    @Test
    @DisplayName("review: characterize lock declarations")
    void shouldCharacterizeLockCapabilityDeclarations() {
        XuguDialect dialect = new XuguDialect();

        assertAll(
                () -> assertFalse(dialect.supportsNoWait()),
                () -> assertFalse(dialect.supportsSkipLocked()),
                () -> assertTrue(dialect.supportsNullPrecedence()),
                () -> assertEquals(RowLockStrategy.COLUMN, dialect.getWriteRowLockStrategy()),
                () -> assertEquals(" for update", dialect.getWriteLockString(LockOptions.WAIT_FOREVER)),
                () -> assertEquals(dialect.getWriteLockString(LockOptions.WAIT_FOREVER), dialect.getReadLockString(LockOptions.WAIT_FOREVER)),
                () -> assertEquals(" for update", dialect.getForUpdateString("alias_ignored"))
        );
    }

    @Test
    @DisplayName("review: characterize for update pagination")
    void shouldCharacterizeForUpdatePaginationRendering() throws Exception {
        String sql = XuguLimitHandler.INSTANCE.processSql(
                "select * from review_type_mapping where active=true order by id for update",
                new Limit(5, 10),
                QueryOptions.NONE
        );

        assertEquals(
                "select * from (select * from review_type_mapping where active=true order by id for update) xugu_lock_page limit 10 offset 5",
                sql
        );
        assertEquals(0, XuguLimitHandler.INSTANCE.bindLimitParametersAtEndOfQuery(new Limit(5, 10), null, 1));
    }

    @Test
    @DisplayName("review: characterize ddl fragments and generators")
    void shouldCharacterizeDdlFragmentsAndGenerationSupport() {
        XuguDialect dialect = new XuguDialect();

        assertAll(
                () -> assertEquals(" drop constraint ", dialect.getDropForeignKeyString()),
                () -> assertEquals("drop constraint", dialect.getDropUniqueKeyString()),
                () -> assertEquals("alter column amount numeric(18,4)", dialect.getAlterColumnTypeString("amount", "numeric(18,4)", "numeric")),
                () -> assertEquals(" comment 'customer'order'", dialect.getTableComment("customer'order")),
                () -> assertNotNull(dialect.getSequenceSupport()),
                () -> assertNotNull(dialect.getSequenceInformationExtractor()),
                () -> assertInstanceOf(XuguIdentityColumnSupport.class, dialect.getIdentityColumnSupport())
        );
    }

    @Test
    @DisplayName("review: characterize sql type preferences")
    void shouldCharacterizeSqlTypePreferences() {
        XuguDialect dialect = new XuguDialect();

        assertAll(
                () -> assertEquals(Types.BOOLEAN, dialect.getPreferredSqlTypeCodeForBoolean()),
                () -> assertEquals(1L, dialect.getFractionalSecondPrecisionInNanos()),
                () -> assertEquals("current_timestamp", dialect.currentTimestamp()),
                () -> assertFalse(dialect.supportsLobValueChangePropagation())
        );
    }

    private static String normalize(String sql) {
        return sql.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    @Entity(name = "ReviewTypeMappingEntity")
    @Table(name = "review_type_mapping")
    static class ReviewTypeMappingEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "active")
        private Boolean active;

        @Column(name = "binary_payload", length = 32)
        private byte[] binaryPayload;

        @Column(name = "national_text")
        @JdbcTypeCode(SqlTypes.NVARCHAR)
        private String nationalText;

        @Column(name = "uuid_value")
        private UUID uuidValue;

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(name = "json_payload")
        private Map<String, Object> jsonPayload;

        @Lob
        @Column(name = "large_text")
        private String largeText;
    }
}
