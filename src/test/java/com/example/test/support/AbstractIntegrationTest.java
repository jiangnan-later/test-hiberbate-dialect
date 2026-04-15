package com.example.test.support;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Locale;
import java.util.Map;

public abstract class AbstractIntegrationTest {

    protected static SessionFactory sessionFactory;
    protected static SqlCaptureInspector sqlCaptureInspector;

    protected static void initSessionFactory(Class<?>... annotatedClasses) {
        initSessionFactory(Map.of(), annotatedClasses);
    }

    protected static void initSessionFactory(
            Map<String, Object> overrides,
            Class<?>... annotatedClasses
    ) {
        sqlCaptureInspector = new SqlCaptureInspector();
        sessionFactory = SessionFactoryBuilderSupport.buildSessionFactory(
                sqlCaptureInspector,
                overrides,
                annotatedClasses
        );
    }

    protected static void destroySessionFactory() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

    protected void clearCapturedSql() {
        sqlCaptureInspector.clear();
    }

    protected String normalizeSql(String sql) {
        return sql.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    protected void inTransaction(SessionConsumer consumer) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        try {
            consumer.accept(session);
            transaction.commit();
        } catch (RuntimeException ex) {
            transaction.rollback();
            throw ex;
        } finally {
            session.close();
        }
    }

    protected <T> T inTransaction(SessionFunction<T> function) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        try {
            T result = function.apply(session);
            transaction.commit();
            return result;
        } catch (RuntimeException ex) {
            transaction.rollback();
            throw ex;
        } finally {
            session.close();
        }
    }

    @FunctionalInterface
    protected interface SessionConsumer {
        void accept(Session session);
    }

    @FunctionalInterface
    protected interface SessionFunction<T> {
        T apply(Session session);
    }
}
