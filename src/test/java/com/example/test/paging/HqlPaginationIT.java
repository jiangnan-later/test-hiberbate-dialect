package com.example.test.paging;

import com.example.test.entity.Order;
import com.example.test.entity.OrderItem;
import com.example.test.entity.Product;
import com.example.test.entity.User;
import com.example.test.support.AbstractIntegrationTest;
import com.example.test.support.TestDataFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HqlPaginationIT extends AbstractIntegrationTest {

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(User.class, Product.class, Order.class, OrderItem.class);
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("HQL 分页应走 Hibernate SQL AST 链路并生成分页 SQL")
    void shouldGeneratePagingSqlThroughHql() {
        String prefix = "hql_page_" + System.nanoTime() + "_";

        try {
            inTransaction(session -> {
                for (int i = 1; i <= 15; i++) {
                    session.persist(TestDataFactory.createUser(prefix, i));
                }
            });

            clearCapturedSql();

            List<User> users = inTransaction((SessionFunction<List<User>>) session -> session.createQuery(
                            "from User where username like :prefix order by id",
                            User.class
                    )
                    .setParameter("prefix", prefix + "%")
                    .setFirstResult(5)
                    .setMaxResults(5)
                    .list());

            assertEquals(5, users.size());
            assertEquals(prefix + 6, users.get(0).getUsername());
            assertEquals(prefix + 10, users.get(4).getUsername());

            String sql = sqlCaptureInspector.findLastSqlContaining(" from users ");
            assertNotNull(sql);

            String normalizedSql = normalizeSql(sql);
            assertTrue(normalizedSql.contains("from users"));
            assertTrue(normalizedSql.contains("order by"));
            assertTrue(normalizedSql.matches(".*limit\\s+\\?,\\s*\\?.*"));
        } finally {
            inTransaction((SessionConsumer) session -> {
                session.createNativeMutationQuery(
                                "delete from users where username like :prefix"
                        )
                        .setParameter("prefix", prefix + "%")
                        .executeUpdate();
            });
        }
    }
}
