package com.example.test;

import com.example.test.entity.Order;
import com.example.test.entity.OrderItem;
import com.example.test.entity.Product;
import com.example.test.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NativePaginationPathIntegrationTest {

    private static SessionFactory sessionFactory;
    private static SqlCaptureInspector sqlCaptureInspector;

    @BeforeAll
    static void setUpAll() {
        TrackingXuguDialect.reset();
        sqlCaptureInspector = new SqlCaptureInspector();

        StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure()
                .applySetting("hibernate.dialect", TrackingXuguDialect.class.getName())
                .applySetting("hibernate.hbm2ddl.auto", "create-drop")
                .applySetting("hibernate.hbm2ddl.halt_on_error", "true")
                .applySetting("hibernate.session_factory.statement_inspector", sqlCaptureInspector)
                .build();

        Metadata metadata = new MetadataSources(standardRegistry)
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(Product.class)
                .addAnnotatedClass(Order.class)
                .addAnnotatedClass(OrderItem.class)
                .getMetadataBuilder()
                .build();

        sessionFactory = metadata.getSessionFactoryBuilder().build();
    }

    @AfterAll
    static void tearDownAll() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @Test
    @DisplayName("Native SQL 分页应触发方言分页处理链路")
    void testNativeQueryPaginationPath() {
        String userPrefix = "native_page_sql_" + System.nanoTime() + "_";

        try {
            executeInTransaction(session -> {
                for (int i = 1; i <= 12; i++) {
                    User user = new User(
                            userPrefix + i,
                            userPrefix + i + "@example.com",
                            "password123"
                    );
                    user.setFirstName("Native");
                    user.setLastName("User" + i);
                    user.setAge(30 + i);
                    session.persist(user);
                }
            });

            TrackingXuguDialect.reset();
            sqlCaptureInspector.clear();

            List<User> users = executeInTransactionWithResult(session -> session.createNativeQuery(
                            "select * from users where username like :prefix order by id for update ",
                            User.class
                    )
                    .setParameter("prefix", userPrefix + "%")
                    .setFirstResult(3)
                    .setMaxResults(4)
                    .list());

            assertTrue(users.size() > 0);
            assertNotNull(users.get(0).getUsername());

            String paginationSql = sqlCaptureInspector.findLastSqlContaining(" from users ");
            assertNotNull(paginationSql);

            String normalizedSql = normalizeSql(paginationSql);
            assertTrue(normalizedSql.contains("from users"));
            assertTrue(normalizedSql.contains("limit"));
//            assertTrue(normalizedSql.contains("offset"));

            assertTrue(TrackingXuguDialect.getLimitHandlerCalls() > 0);
            assertEquals(0, TrackingXuguDialect.getSqlAstTranslatorFactoryCalls());
        } finally {
            executeInTransaction(session -> session.createNativeMutationQuery(
                            "delete from users where username like :prefix"
                    )
                    .setParameter("prefix", userPrefix + "%")
                    .executeUpdate());
        }
    }

    private static void executeInTransaction(SessionConsumer consumer) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        try {
            consumer.accept(session);
            transaction.commit();
        } catch (Exception ex) {
            transaction.rollback();
            throw ex;
        } finally {
            session.close();
        }
    }

    private static <T> T executeInTransactionWithResult(SessionFunction<T> function) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        try {
            T result = function.apply(session);
            transaction.commit();
            return result;
        } catch (Exception ex) {
            transaction.rollback();
            throw ex;
        } finally {
            session.close();
        }
    }

    private static String normalizeSql(String sql) {
        return sql.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    @FunctionalInterface
    private interface SessionConsumer {
        void accept(Session session);
    }

    @FunctionalInterface
    private interface SessionFunction<T> {
        T apply(Session session);
    }

    private static class SqlCaptureInspector implements StatementInspector {

        private final List<String> sqlStatements = new CopyOnWriteArrayList<>();

        @Override
        public String inspect(String sql) {
            sqlStatements.add(sql);
            return sql;
        }

        void clear() {
            sqlStatements.clear();
        }

        String findLastSqlContaining(String keyword) {
            List<String> snapshot = new ArrayList<>(sqlStatements);
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                String sql = snapshot.get(i).toLowerCase(Locale.ROOT);
                if (sql.contains(keyword.toLowerCase(Locale.ROOT))) {
                    return snapshot.get(i);
                }
            }
            return null;
        }
    }
}
