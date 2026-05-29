package com.example.test.dialect;

import com.xugu.dialect.XuguDialect;
import com.xugu.dialect.pagination.XuguLimitHandler;
import jakarta.persistence.CacheRetrieveMode;
import jakarta.persistence.CacheStoreMode;
import org.hibernate.FlushMode;
import org.hibernate.LockOptions;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.graph.spi.AppliedGraph;
import org.hibernate.query.ResultListTransformer;
import org.hibernate.query.TupleTransformer;
import org.hibernate.query.spi.Limit;
import org.hibernate.query.spi.QueryOptions;
import org.hibernate.sql.ast.spi.ParameterMarkerStrategy;

import java.util.List;
import java.util.Set;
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
    @DisplayName("Hibernate 7.1 参数化分页入口也应保持 for update 可执行")
    void shouldRenderParameterizedForUpdatePagingSql() {
        XuguLimitHandler limitHandler = XuguLimitHandler.INSTANCE;
        QueryOptions queryOptions = new LimitOnlyQueryOptions(new Limit(20, 10));
        ParameterMarkerStrategy markerStrategy = (position, jdbcType) -> "?";

        String sql = limitHandler.processSql(
                "select * from users order by id for update",
                0,
                markerStrategy,
                queryOptions
        );

        assertEquals("select * from (select * from users order by id for update) xugu_lock_page limit 10 offset 20", sql);
    }

    private record LimitOnlyQueryOptions(Limit limit) implements QueryOptions {

        @Override
        public Integer getTimeout() {
            return null;
        }

        @Override
        public FlushMode getFlushMode() {
            return null;
        }

        @Override
        public Boolean isReadOnly() {
            return null;
        }

        @Override
        public AppliedGraph getAppliedGraph() {
            return null;
        }

        @Override
        public TupleTransformer<?> getTupleTransformer() {
            return null;
        }

        @Override
        public ResultListTransformer<?> getResultListTransformer() {
            return null;
        }

        @Override
        public Boolean isResultCachingEnabled() {
            return null;
        }

        @Override
        public CacheRetrieveMode getCacheRetrieveMode() {
            return null;
        }

        @Override
        public CacheStoreMode getCacheStoreMode() {
            return null;
        }

        @Override
        public String getResultCacheRegionName() {
            return null;
        }

        @Override
        public Boolean getQueryPlanCachingEnabled() {
            return null;
        }

        @Override
        public Set<String> getEnabledFetchProfiles() {
            return Set.of();
        }

        @Override
        public Set<String> getDisabledFetchProfiles() {
            return Set.of();
        }

        @Override
        public LockOptions getLockOptions() {
            return LockOptions.NONE;
        }

        @Override
        public String getComment() {
            return null;
        }

        @Override
        public List<String> getDatabaseHints() {
            return List.of();
        }

        @Override
        public Integer getFetchSize() {
            return null;
        }

        @Override
        public Limit getLimit() {
            return limit;
        }
    }
}
