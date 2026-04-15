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

public class HibernatePaginationSqlIntegrationTest {

    private static SessionFactory sessionFactory;
    private static SqlCaptureInspector sqlCaptureInspector;

    @BeforeAll
    static void setUpAll() {
        sqlCaptureInspector = new SqlCaptureInspector();

        StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure()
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
    @DisplayName("Hibernate 分页链路应生成 limit offset SQL")
    void testPaginationSqlThroughHibernateQuery() {
        String userPrefix = "page_sql_" + System.nanoTime() + "_";
        try {
            executeInTransaction(session -> {
                for (int i = 1; i <= 15; i++) {
                    User user = new User(
                            userPrefix + i,
                            userPrefix + i + "@example.com",
                            "password123"
                    );
                    user.setFirstName("Page");
                    user.setLastName("User" + i);
                    user.setAge(20 + i);
                    session.persist(user);
                }
            });

            sqlCaptureInspector.clear();

            List<User> pageUsers = executeInTransactionWithResult(session -> session.createQuery(
                            "from User where username like :prefix order by id",
                            User.class
                    )
                    .setParameter("prefix", userPrefix + "%")
                    .setFirstResult(5)
                    .setMaxResults(5)
                    .list());

            assertEquals(5, pageUsers.size());
            assertEquals(userPrefix + 6, pageUsers.get(0).getUsername());
            assertEquals(userPrefix + 10, pageUsers.get(4).getUsername());

            String paginationSql = sqlCaptureInspector.findLastSqlContaining(" from users ");
            assertNotNull(paginationSql);

            String normalizedSql = normalizeSql(paginationSql);
            assertTrue(normalizedSql.contains("from users"));
            assertTrue(normalizedSql.contains("order by"));
            assertTrue(normalizedSql.matches(".*limit\\s+\\?,\\s*\\?.*"));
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
