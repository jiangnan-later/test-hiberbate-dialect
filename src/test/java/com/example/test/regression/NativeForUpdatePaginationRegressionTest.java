package com.example.test.regression;

import com.example.test.TrackingXuguDialect;
import com.example.test.entity.Order;
import com.example.test.entity.OrderItem;
import com.example.test.entity.Product;
import com.example.test.entity.User;
import com.example.test.support.AbstractIntegrationTest;
import com.example.test.support.SessionFactoryBuilderSupport;
import com.example.test.support.TestDataFactory;
import org.hibernate.exception.GenericJDBCException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeForUpdatePaginationRegressionTest extends AbstractIntegrationTest {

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
    @DisplayName("Native SQL 叠加 for update 与分页时当前会触发语法异常")
    void shouldCharacterizeKnownFailureForNativeForUpdatePagination() {
        String prefix = "native_lock_page_" + System.nanoTime() + "_";

        try {
            inTransaction(session -> {
                for (int i = 1; i <= 6; i++) {
                    session.persist(TestDataFactory.createUser(prefix, i));
                }
            });

            GenericJDBCException exception = assertThrows(GenericJDBCException.class, () -> inTransaction((SessionFunction<List<User>>) session ->
                    session.createNativeQuery(
                                    "select * from users where username like :prefix order by id for update",
                                    User.class
                            )
                            .setParameter("prefix", prefix + "%")
                            .setFirstResult(1)
                            .setMaxResults(2)
                            .list()
            ));

            String message = exception.getMessage().toLowerCase();
            assertTrue(message.contains("syntax") || message.contains("语法"));
            assertTrue(TrackingXuguDialect.getLimitHandlerCalls() > 0);
        } finally {
            inTransaction(session -> {
                session.createMutationQuery(
                                "delete from User where username like :prefix"
                        )
                        .setParameter("prefix", prefix + "%")
                        .executeUpdate();
            });
        }
    }
}
