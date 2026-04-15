package com.example.test.dialect;

import com.xugu.dialect.XuguDialect;
import com.xugu.dialect.pagination.XuguLimitHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguDialectUnitTest {

    @Test
    @DisplayName("方言应暴露核心扩展点")
    void shouldExposeDialectExtensionPoints() {
        XuguDialect dialect = new XuguDialect();

        assertNotNull(dialect.getSqlAstTranslatorFactory());
        assertNotNull(dialect.getIdentityColumnSupport());
        assertNotNull(dialect.getSequenceSupport());
        assertNotNull(dialect.getCurrentTimestampSelectString());
        assertTrue(dialect.getMaxAliasLength() > 0);
        assertTrue(dialect.getMaxIdentifierLength() > 0);
    }

    @Test
    @DisplayName("方言应返回虚谷分页处理器与转义符")
    void shouldReturnXuguSpecificHandlerAndQuotes() {
        XuguDialect dialect = new XuguDialect();

        assertSame(XuguLimitHandler.INSTANCE, dialect.getLimitHandler());
        assertEquals('`', dialect.openQuote());
        assertEquals('`', dialect.closeQuote());
    }
}
