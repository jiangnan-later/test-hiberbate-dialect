package com.example.test.paging;

import com.example.test.entity.Order;
import com.example.test.entity.OrderItem;
import com.example.test.entity.Product;
import com.example.test.entity.User;
import com.example.test.support.AbstractIntegrationTest;
import com.example.test.support.SessionFactoryBuilderSupport;
import com.example.test.support.TestDataFactory;
import com.example.test.support.TrackingXuguDialect;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativePaginationIT extends AbstractIntegrationTest {

    @BeforeAll
    static void setUpAll() {
        initSessionFactory(
                SessionFactoryBuilderSupport.createSettings(TrackingXuguDialect.class.getName()),
                User.class, Product.class, Order.class, OrderItem.class
        );
    }

    @AfterAll
    static void tearDownAll() {
        destroySessionFactory();
    }

    @Test
    @DisplayName("Native SQL 分页应走方言 LimitHandler 链路")
    void shouldUseLimitHandlerForNativePagination() {
        String prefix = "native_page_" + System.nanoTime() + "_";

        try {
            inTransaction(session -> {
                for (int i = 1; i <= 12; i++) {
                    session.persist(TestDataFactory.createUser(prefix, i));
                }
            });

            TrackingXuguDialect.reset();
            clearCapturedSql();

            List<User> users = inTransaction((SessionFunction<List<User>>) session -> session.createNativeQuery(
                            "select * from users where username like :prefix order by id",
                            User.class
                    )
                    .setParameter("prefix", prefix + "%")
                    .setFirstResult(3)
                    .setMaxResults(4)
                    .list());

            assertTrue(users.size() > 0);
            assertNotNull(users.get(0).getUsername());

            String sql = sqlCaptureInspector.findLastSqlContaining(" from users ");
            assertNotNull(sql);

            String normalizedSql = normalizeSql(sql);
            assertTrue(normalizedSql.contains("limit"));
            assertTrue(normalizedSql.contains("offset"));
            assertTrue(TrackingXuguDialect.getLimitHandlerCalls() > 0);
            assertEquals(0, TrackingXuguDialect.getSqlAstTranslatorFactoryCalls());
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
