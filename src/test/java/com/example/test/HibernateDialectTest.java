package com.example.test;

import com.example.test.entity.User;
import com.example.test.entity.Product;
import com.example.test.entity.Order;
import com.example.test.entity.OrderItem;
import com.example.test.dao.UserDAO;
import com.example.test.dao.ProductDAO;
import com.example.test.dao.BatchOperationDAO;
import com.example.test.support.SessionFactoryBuilderSupport;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class HibernateDialectTest {
    
    private static SessionFactory sessionFactory;
    private UserDAO userDAO;
    private ProductDAO productDAO;
    private BatchOperationDAO batchOperationDAO;
        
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
    void setUp() {
        cleanDatabase();
        userDAO = new UserDAO(sessionFactory);
        productDAO = new ProductDAO(sessionFactory);
        batchOperationDAO = new BatchOperationDAO(sessionFactory);
    }

    private void cleanDatabase() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.createMutationQuery("delete from OrderItem").executeUpdate();
            session.createMutationQuery("delete from Order").executeUpdate();
            session.createMutationQuery("delete from Product").executeUpdate();
            session.createMutationQuery("delete from User").executeUpdate();
            session.getTransaction().commit();
        }
    }
    
    @Test
    @DisplayName("测试用户创建和查询")
    void testUserCreateAndFind() {
        User user = new User("testuser", "test@example.com", "password123");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setAge(25);
        
        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));
        
        assertNotNull(savedUser.getId());
        
        Optional<User> foundUser = userDAO.executeInTransactionWithResult(() -> userDAO.findById(savedUser.getId()));
        assertTrue(foundUser.isPresent());
        assertEquals("testuser", foundUser.get().getUsername());
        assertEquals("test@example.com", foundUser.get().getEmail());
        assertEquals(25, foundUser.get().getAge());
    }
    
    @Test
    @DisplayName("测试用户更新")
    void testUserUpdate() {
        User user = new User("updatetest", "update@example.com", "password123");
        user.setAge(30);
        
        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));
        
        savedUser.setAge(31);
        savedUser.setFirstName("Updated");
        
        User updatedUser = userDAO.executeInTransactionWithResult(() -> userDAO.update(savedUser));
        
        assertEquals(31, updatedUser.getAge());
        assertEquals("Updated", updatedUser.getFirstName());
    }
    
    @Test
    @DisplayName("测试用户删除")
    void testUserDelete() {
        User user = new User("deletetest", "delete@example.com", "password123");
        
        User savedUser = userDAO.executeInTransactionWithResult(() -> userDAO.save(user));
        Long userId = savedUser.getId();
        
        assertTrue(userDAO.executeInTransactionWithResult(() -> userDAO.existsById(userId)));
        
        userDAO.executeInTransaction(() -> userDAO.deleteById(userId));
        
        assertFalse(userDAO.executeInTransactionWithResult(() -> userDAO.existsById(userId)));
    }
    
    @Test
    @DisplayName("测试产品创建和查询")
    void testProductCreateAndFind() {
        Product product = new Product(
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
        assertEquals(new BigDecimal("99.99"), foundProduct.get().getPrice());
        assertEquals(100, foundProduct.get().getStockQuantity());
    }
    
    @Test
    @DisplayName("测试按条件查询用户")
    void testUserFindByConditions() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            User user = new User("user" + i, "user" + i + "@example.com", "password123");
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
    @DisplayName("测试按条件查询产品")
    void testProductFindByConditions() {
        String category = "Electronics-" + System.nanoTime();
        List<Product> products = new ArrayList<>();
        products.add(new Product("Laptop", "Gaming Laptop", new BigDecimal("1200.00"), 50, "LAP-" + System.nanoTime(), category));
        products.add(new Product("Mouse", "Gaming Mouse", new BigDecimal("5000.00"), 200, "MOU-" + System.nanoTime(), category));
        products.add(new Product("Keyboard", "Mechanical Keyboard", new BigDecimal("10000.00"), 150, "KEY-" + System.nanoTime(), category));
        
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
    @DisplayName("测试批量插入用户")
    void testBatchInsertUsers() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            User user = new User("batchuser" + i, "batchuser" + i + "@example.com", "password123");
            user.setFirstName("Batch" + i);
            user.setLastName("User");
            user.setAge(20 + (i % 50));
            users.add(user);
        }
        
        batchOperationDAO.batchInsertUsers(users);
        
        long userCount = userDAO.executeInTransactionWithResult(() -> userDAO.count());
        assertTrue(userCount >= 100);
    }
    
    @Test
    @DisplayName("测试批量插入产品")
    void testBatchInsertProducts() {
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            Product product = new Product(
                    "Batch Product " + i,
                    "Description for batch product " + i,
                    new BigDecimal(10.00 + i),
                    100 + i,
                    "BATCH-" + String.format("%03d", i),
                    "Test Category"
            );
            products.add(product);
        }
        
        batchOperationDAO.batchInsertProducts(products);
        
        long productCount = productDAO.executeInTransactionWithResult(() -> productDAO.count());
        assertTrue(productCount >= 50);
    }
    
    @Test
    @DisplayName("测试批量更新用户年龄")
    void testBatchUpdateUserAges() {
        List<User> users = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();
        
        for (int i = 1; i <= 20; i++) {
            User user = new User("updateuser" + i, "updateuser" + i + "@example.com", "password123");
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
    @DisplayName("测试批量更新产品价格")
    void testBatchUpdateProductPrices() {
        List<Product> products = new ArrayList<>();
        List<Long> productIds = new ArrayList<>();
        
        for (int i = 1; i <= 15; i++) {
            Product product = new Product(
                    "Update Product " + i,
                    "Description",
                    new BigDecimal("100.00"),
                    50,
                    "UPDATE-" + String.format("%03d", i),
                    "Test"
            );
            products.add(product);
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
    @DisplayName("测试分页查询")
    void testPagination() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            User user = new User("pageuser" + i, "pageuser" + i + "@example.com", "password123");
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
    @DisplayName("测试自定义函数")
    void testCustomFunctions() {
        User user = new User("customtest", "custom@example.com", "password123");
        user.setFirstName("Custom");
        user.setLastName("Test");
        user.setAge(35);

        Product product = new Product(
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
        
        BigDecimal totalValue = productDAO.executeInTransactionWithResult(() -> productDAO.calculateTotalInventoryValue());
        assertNotNull(totalValue);
        assertEquals(0, new BigDecimal("100.00").compareTo(totalValue));
    }
    
    @Test
    @DisplayName("测试批量删除")
    void testBatchDelete() {
        List<User> users = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();
        
        for (int i = 1; i <= 10; i++) {
            User user = new User("deleteuser" + i, "deleteuser" + i + "@example.com", "password123");
            user.setAge(15 + i);
            users.add(user);
        }
        
        userDAO.executeInTransaction(() -> {
            for (User user : users) {
                User saved = userDAO.save(user);
                userIds.add(saved.getId());
            }
        });
        
        long initialCount = userDAO.executeInTransactionWithResult(() -> userDAO.count());
        
        batchOperationDAO.batchDeleteUsers(userIds);
        
        long finalCount = userDAO.executeInTransactionWithResult(() -> userDAO.count());
        assertEquals(initialCount - 10, finalCount);
    }
}
