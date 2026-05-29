package com.example.test.dialect;

import com.xugu.dialect.XuguDialect;
import com.xugu.dialect.pagination.XuguLimitHandler;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.query.spi.Limit;
import org.hibernate.query.spi.QueryOptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguLimitHandlerUnitTest {

    @Test
    @DisplayName("XuguDialect 应返回 XuguLimitHandler 单例")
    void shouldReturnSingletonLimitHandler() {
        XuguDialect dialect = new XuguDialect();

        LimitHandler limitHandler = dialect.getLimitHandler();

        assertSame(XuguLimitHandler.INSTANCE, limitHandler);
        assertTrue(limitHandler.supportsLimit());
    }

    @Test
    @DisplayName("仅 limit 的分页应生成 limit SQL")
    void shouldRenderLimitOnlySql() {
        XuguLimitHandler limitHandler = XuguLimitHandler.INSTANCE;

        String sql = limitHandler.processSql(
                "select * from users order by id",
                new Limit(null, 10),
                QueryOptions.NONE
        );

        assertEquals("select * from users order by id limit 10", sql);
        assertTrue(limitHandler.supportsLimit());
    }

    @Test
    @DisplayName("limit 加 offset 的分页应生成 offset SQL")
    void shouldRenderLimitAndOffsetSql() {
        XuguLimitHandler limitHandler = XuguLimitHandler.INSTANCE;

        String sql = limitHandler.processSql(
                "select * from users order by id",
                new Limit(20, 10),
                QueryOptions.NONE
        );

        assertEquals("select * from users order by id limit 10 offset 20", sql);
        assertTrue(limitHandler.supportsOffset());
    }

    @Test
    @DisplayName("for update 场景应在锁子句后拼接分页 SQL")
    void shouldRenderForUpdatePagingSql() {
        XuguLimitHandler limitHandler = XuguLimitHandler.INSTANCE;

        String sql = limitHandler.processSql(
                "select * from users order by id for update",
                new Limit(20, 10),
                QueryOptions.NONE
        );

        assertEquals("select * from users order by id for update limit 10 offset 20", sql);
    }
}
