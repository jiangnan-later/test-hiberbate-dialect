package com.example.test.crud;

import com.example.test.dao.BatchOperationDAO;
import com.example.test.dao.ProductDAO;
import com.example.test.dao.UserDAO;
import com.example.test.entity.Order;
import com.example.test.entity.OrderItem;
import com.example.test.entity.Product;
import com.example.test.entity.User;
import com.example.test.support.SessionFactoryBuilderSupport;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DaoWorkflowIT {

    private static SessionFactory sessionFactory;

    private UserDAO userDAO;
    private ProductDAO productDAO;
    private BatchOperationDAO batchOperationDAO;
    private String testRunToken;

    @BeforeAll
    static void setUpAll() {
        sessionFactory = SessionFactoryBuilderSupport.buildSessionFactory(
                null,
                Map.of(),
                User.class,
                Product.class,
                Order.class,
                OrderItem.class
        );
    }

    @AfterAll
    static void tearDownAll() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        testRunToken = buildTestRunToken(testInfo);
        userDAO = new UserDAO(sessionFactory);
        productDAO = new ProductDAO(sessionFactory);
        batchOperationDAO = new BatchOperationDAO(sessionFactory);
    }

    @AfterEach
    void cleanUpTestData() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.createNativeMutationQuery("delete from order_items").executeUpdate();
            session.createNativeMutationQuery("delete from orders").executeUpdate();
            session.createNativeMutationQuery("delete from products where sku like :skuPrefix or category like :categoryPrefix")
                    .setParameter("skuPrefix", uniqueSkuPrefix() + "%")
                    .setParameter("categoryPrefix", uniqueCategoryPrefix() + "%")
                    .executeUpdate();
            session.createNativeMutationQuery("delete from users where username like :userPrefix or email like :emailPrefix")
                    .setParameter("userPrefix", uniqueUserPrefix() + "%")
                    .setParameter("emailPrefix", uniqueUserPrefix() + "%@example.com")
                    .executeUpdate();
            session.getTransaction().commit();
        } catch (RuntimeException ignored) {
            // 清理失败不覆盖原始断言结果
        }
    }

    private String buildTestRunToken(TestInfo testInfo) {
        String methodName = testInfo.getTestMethod()
                .map(method -> method.getName().toLowerCase())
                .orElse("test");
        return Integer.toUnsignedString(methodName.hashCode(), 36)
                + "_"
                + Long.toUnsignedString(System.nanoTime(), 36);
    }

    private String uniqueUserPrefix() {
        return "u_" + testRunToken + "_";
    }

    private String uniqueSkuPrefix() {
        return "sku_" + testRunToken + "_";
    }

    private String uniqueCategoryPrefix() {
        return "cat_" + testRunToken + "_";
    }

    private User buildUser(String baseName) {
        String uniqueValue = uniqueUserPrefix() + baseName;
        return new User(uniqueValue, uniqueValue + "@example.com", "password123");
    }

    private Product buildProduct(
            String name,
            String description,
            BigDecimal price,
            int stockQuantity,
            String skuBase,
            String categoryBase
    ) {
        return new Product(
                name,
                description,
                price,
                stockQuantity,
                uniqueSkuPrefix() + skuBase,
                uniqueCategoryPrefix() + categoryBase
        );
    }

    @Test
    @DisplayName("用户创建和查询应可正常执行")
    void shouldCreateAndFindUser() {
        User user = buildUser("testuser");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setAge(25);

        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));

        assertNotNull(savedUser.getId());

        Optional<User> foundUser = userDAO.executeInTransactionWithResult(() -> userDAO.findById(savedUser.getId()));
        assertTrue(foundUser.isPresent());
        assertEquals(user.getUsername(), foundUser.get().getUsername());
        assertEquals(user.getEmail(), foundUser.get().getEmail());
        assertEquals(25, foundUser.get().getAge());
    }

    @Test
    @DisplayName("用户更新应可正确回写")
    void shouldUpdateUser() {
        User user = buildUser("updatetest");
        user.setAge(30);

        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));

        savedUser.setAge(31);
        savedUser.setFirstName("Updated");

        User updatedUser = userDAO.executeInTransactionWithResult(() -> userDAO.update(savedUser));

        assertEquals(31, updatedUser.getAge());
        assertEquals("Updated", updatedUser.getFirstName());
    }

    @Test
    @DisplayName("用户删除应可正确生效")
    void shouldDeleteUser() {
        User user = buildUser("deletetest");

        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));
        Long userId = savedUser.getId();

        assertTrue(userDAO.executeInTransactionWithResult(() -> userDAO.existsById(userId)));

        userDAO.executeInTransaction(() -> userDAO.deleteById(userId));

        assertFalse(userDAO.executeInTransactionWithResult(() -> userDAO.existsById(userId)));
    }

    @Test
    @DisplayName("产品创建和查询应可正常执行")
    void shouldCreateAndFindProduct() {
        Product product = buildProduct(
                "Test Product",
                "Test Description",
                new BigDecimal("99.99"),
                100,
                "TEST-001",
                "Electronics"
        );

        Product savedProduct = productDAO.executeInTransactionWithResult(() -> productDAO.save(product));

        assertNotNull(savedProduct.getId());

        Optional<Product> foundProduct = productDAO.executeInTransactionWithResult(() -> productDAO.findById(savedProduct.getId()));
        assertTrue(foundProduct.isPresent());
        assertEquals("Test Product", foundProduct.get().getName());
        assertEquals(0, new BigDecimal("99.99").compareTo(foundProduct.get().getPrice()));
        assertEquals(100, foundProduct.get().getStockQuantity());
    }

    @Test
    @DisplayName("按年龄和姓名条件查询用户应返回预期结果")
    void shouldFindUsersByConditions() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            User user = buildUser("user" + i);
            user.setFirstName("First" + i);
            user.setLastName("Last" + i);
            user.setAge(20 + i);
            users.add(user);
        }

        userDAO.executeInTransaction(() -> {
            for (User user : users) {
                userDAO.save(user);
            }
        });

        List<User> usersByAgeRange = userDAO.executeInTransactionWithResult(() -> userDAO.findByAgeRange(22, 25));
        assertTrue(usersByAgeRange.size() >= 2);

        List<User> usersByName = userDAO.executeInTransactionWithResult(() -> userDAO.findByNameContaining("First"));
        assertTrue(usersByName.size() >= 5);
    }

    @Test
    @DisplayName("按分类和价格区间查询产品应返回预期结果")
    void shouldFindProductsByConditions() {
        String category = uniqueCategoryPrefix() + "electronics";
        List<Product> products = new ArrayList<>();
        products.add(new Product("Laptop", "Gaming Laptop", new BigDecimal("1200.00"), 50, uniqueSkuPrefix() + "lap", category));
        products.add(new Product("Mouse", "Gaming Mouse", new BigDecimal("5000.00"), 200, uniqueSkuPrefix() + "mou", category));
        products.add(new Product("Keyboard", "Mechanical Keyboard", new BigDecimal("10000.00"), 150, uniqueSkuPrefix() + "key", category));

        productDAO.executeInTransaction(() -> {
            for (Product product : products) {
                productDAO.save(product);
            }
        });

        List<Product> electronics = productDAO.executeInTransactionWithResult(() -> productDAO.findByCategory(category));
        assertEquals(3, electronics.size());

        List<Product> priceRange = productDAO.executeInTransactionWithResult(() ->
                productDAO.findByPriceRange(new BigDecimal("9999.00"), new BigDecimal("10001.00")));
        assertEquals(1, priceRange.size());
        assertEquals("Keyboard", priceRange.get(0).getName());
    }

    @Test
    @DisplayName("批量插入用户应可成功落库")
    void shouldBatchInsertUsers() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            User user = buildUser("batchuser" + i);
            user.setFirstName("Batch" + i);
            user.setLastName("User");
            user.setAge(20 + (i % 50));
            users.add(user);
        }

        batchOperationDAO.batchInsertUsers(users);

        long userCount = userDAO.executeInTransactionWithResult(userDAO::count);
        assertTrue(userCount >= 100);
    }

    @Test
    @DisplayName("批量插入产品应可成功落库")
    void shouldBatchInsertProducts() {
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            products.add(buildProduct(
                    "Batch Product " + i,
                    "Description for batch product " + i,
                    new BigDecimal(10.00 + i),
                    100 + i,
                    "BATCH-" + String.format("%03d", i),
                    "Test Category"
            ));
        }

        batchOperationDAO.batchInsertProducts(products);

        long productCount = productDAO.executeInTransactionWithResult(productDAO::count);
        assertTrue(productCount >= 50);
    }

    @Test
    @DisplayName("批量更新用户年龄应可正确生效")
    void shouldBatchUpdateUserAges() {
        List<User> users = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();

        for (int i = 1; i <= 20; i++) {
            User user = buildUser("updateuser" + i);
            user.setAge(25);
            users.add(user);
        }

        userDAO.executeInTransaction(() -> {
            for (User user : users) {
                User saved = userDAO.save(user);
                userIds.add(saved.getId());
            }
        });

        batchOperationDAO.batchUpdateUserAges(userIds, 5);

        for (Long userId : userIds) {
            Optional<User> user = userDAO.executeInTransactionWithResult(() -> userDAO.findById(userId));
            assertTrue(user.isPresent());
            assertEquals(30, user.get().getAge());
        }
    }

    @Test
    @DisplayName("批量更新产品价格应可正确生效")
    void shouldBatchUpdateProductPrices() {
        List<Product> products = new ArrayList<>();
        List<Long> productIds = new ArrayList<>();

        for (int i = 1; i <= 15; i++) {
            products.add(buildProduct(
                    "Update Product " + i,
                    "Description",
                    new BigDecimal("100.00"),
                    50,
                    "UPDATE-" + String.format("%03d", i),
                    "Test"
            ));
        }

        productDAO.executeInTransaction(() -> {
            for (Product product : products) {
                Product saved = productDAO.save(product);
                productIds.add(saved.getId());
            }
        });

        batchOperationDAO.batchUpdateProductPrices(productIds, new BigDecimal("1.10"));

        for (Long productId : productIds) {
            Optional<Product> product = productDAO.executeInTransactionWithResult(() -> productDAO.findById(productId));
            assertTrue(product.isPresent());
            assertEquals(0, new BigDecimal("110.00").compareTo(product.get().getPrice()));
        }
    }

    @Test
    @DisplayName("分页查询应返回稳定页大小")
    void shouldPaginateUsers() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            User user = buildUser("pageuser" + i);
            user.setAge(20 + i);
            users.add(user);
        }

        userDAO.executeInTransaction(() -> {
            for (User user : users) {
                userDAO.save(user);
            }
        });

        List<User> firstPage = userDAO.executeInTransactionWithResult(() -> userDAO.findByPage(1, 10));
        assertEquals(10, firstPage.size());

        List<User> secondPage = userDAO.executeInTransactionWithResult(() -> userDAO.findByPage(2, 10));
        assertEquals(10, secondPage.size());
    }

    @Test
    @DisplayName("统计查询应可返回非空结果")
    void shouldExecuteStatisticsQueries() {
        User user = buildUser("customtest");
        user.setFirstName("Custom");
        user.setLastName("Test");
        user.setAge(35);

        Product product = buildProduct(
                "Custom Product",
                "Aggregate Test",
                new BigDecimal("20.00"),
                5,
                "CUSTOM-001",
                "Test"
        );

        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));
        productDAO.executeInTransactionWithResult(() -> productDAO.save(product));

        assertNotNull(savedUser.getId());

        long countByAge = userDAO.executeInTransactionWithResult(() -> userDAO.countByAgeGreaterThan(30));
        assertTrue(countByAge >= 1);

        long productCount = productDAO.executeInTransactionWithResult(productDAO::count);
        assertTrue(productCount >= 1);
    }

    @Test
    @DisplayName("批量删除应只删除目标数据")
    void shouldBatchDeleteUsers() {
        List<User> users = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            User user = buildUser("deleteuser" + i);
            user.setAge(15 + i);
            users.add(user);
        }

        userDAO.executeInTransaction(() -> {
            for (User user : users) {
                User saved = userDAO.save(user);
                userIds.add(saved.getId());
            }
        });

        long initialCount = userDAO.executeInTransactionWithResult(userDAO::count);

        batchOperationDAO.batchDeleteUsers(userIds);

        long finalCount = userDAO.executeInTransactionWithResult(userDAO::count);
        assertEquals(initialCount - 10, finalCount);
    }
}
