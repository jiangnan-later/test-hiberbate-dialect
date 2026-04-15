package com.example.test.support;

import com.xugu.dialect.XuguDialect;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.sql.ast.SqlAstTranslatorFactory;

import java.util.concurrent.atomic.AtomicInteger;

public class TrackingXuguDialect extends XuguDialect {

    private static final AtomicInteger LIMIT_HANDLER_CALLS = new AtomicInteger();
    private static final AtomicInteger SQL_AST_TRANSLATOR_FACTORY_CALLS = new AtomicInteger();

    @Override
    public LimitHandler getLimitHandler() {
        LIMIT_HANDLER_CALLS.incrementAndGet();
        return super.getLimitHandler();
    }

    @Override
    public SqlAstTranslatorFactory getSqlAstTranslatorFactory() {
        SQL_AST_TRANSLATOR_FACTORY_CALLS.incrementAndGet();
        return super.getSqlAstTranslatorFactory();
    }

    public static void reset() {
        LIMIT_HANDLER_CALLS.set(0);
        SQL_AST_TRANSLATOR_FACTORY_CALLS.set(0);
    }

    public static int getLimitHandlerCalls() {
        return LIMIT_HANDLER_CALLS.get();
    }

    public static int getSqlAstTranslatorFactoryCalls() {
        return SQL_AST_TRANSLATOR_FACTORY_CALLS.get();
    }
}
