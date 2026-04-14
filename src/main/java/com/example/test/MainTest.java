package com.example.test;

import com.example.test.entity.User;
import com.example.test.entity.Product;
import com.example.test.dao.UserDAO;
import com.example.test.dao.ProductDAO;
import com.example.test.dao.BatchOperationDAO;
import com.example.test.util.HibernateUtil;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainTest {
    
    public static void main(String[] args) {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        
        UserDAO userDAO = new UserDAO(sessionFactory);
        ProductDAO productDAO = new ProductDAO(sessionFactory);
        BatchOperationDAO batchOperationDAO = new BatchOperationDAO(sessionFactory);
        
        System.out.println("=== Hibernate 6 自定义方言测试开始 ===");
        
        try {
            testBasicCRUD(userDAO, productDAO);
            testCustomFunctions(userDAO, productDAO);
            testBatchOperations(batchOperationDAO, userDAO, productDAO);
            testAdvancedQueries(userDAO, productDAO);
            
            System.out.println("=== 所有测试通过！自定义方言工作正常 ===");
        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sessionFactory.close();
            HibernateUtil.shutdown();
        }
    }
    
    private static void testBasicCRUD(UserDAO userDAO, ProductDAO productDAO) {
        System.out.println("\n--- 测试基本增删改查 ---");
        
        userDAO.executeInTransaction(() -> {
            User user = new User("testuser", "test@example.com", "password123");
            user.setFirstName("张");
            user.setLastName("三");
            user.setAge(25);
            
            User savedUser = userDAO.save(user);
            System.out.println("创建用户: " + savedUser);
            
            savedUser.setAge(26);
            User updatedUser = userDAO.update(savedUser);
            System.out.println("更新用户年龄: " + updatedUser.getAge());
            
            Optional<User> foundUser = userDAO.findById(savedUser.getId());
            System.out.println("查询用户: " + foundUser.isPresent());
            
            long userCount = userDAO.count();
            System.out.println("用户总数: " + userCount);
        });
        
        productDAO.executeInTransaction(() -> {
            Product product = new Product(
                    "测试产品",
                    "这是一个测试产品",
                    new BigDecimal("199.99"),
                    100,
                    "TEST-001",
                    "电子产品"
            );
            
            Product savedProduct = productDAO.save(product);
            System.out.println("创建产品: " + savedProduct);
            
            Optional<Product> foundProduct = productDAO.findById(savedProduct.getId());
            System.out.println("查询产品: " + foundProduct.isPresent());
            
            long productCount = productDAO.count();
            System.out.println("产品总数: " + productCount);
        });
    }
    
    private static void testCustomFunctions(UserDAO userDAO, ProductDAO productDAO) {
        System.out.println("\n--- 测试自定义函数 ---");
        
        userDAO.executeInTransaction(() -> {
            List<User> users = userDAO.findUsersSortedByAge();
            System.out.println("按年龄排序的用户数量: " + users.size());
            
            long countByAge = userDAO.countByAgeGreaterThan(20);
            System.out.println("年龄大于20的用户数量: " + countByAge);
            
            List<User> usersByName = userDAO.findByNameContaining("张");
            System.out.println("包含'张'的用户数量: " + usersByName.size());
        });
        
        productDAO.executeInTransaction(() -> {
            List<Product> activeProducts = productDAO.findActiveProducts();
            System.out.println("活跃产品数量: " + activeProducts.size());
            
            BigDecimal totalValue = productDAO.calculateTotalInventoryValue();
            System.out.println("库存总价值: " + totalValue);
            
            List<Product> electronics = productDAO.findByCategory("电子产品");
            System.out.println("电子产品数量: " + electronics.size());
        });
    }
    
    private static void testBatchOperations(BatchOperationDAO batchDAO, UserDAO userDAO, ProductDAO productDAO) {
        System.out.println("\n--- 测试批量操作 ---");
        
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            User user = new User("batchuser" + i, "batchuser" + i + "@example.com", "password123");
            user.setFirstName("批量" + i);
            user.setLastName("用户");
            user.setAge(20 + (i % 30));
            users.add(user);
        }
        
        batchDAO.batchInsertUsers(users);
        System.out.println("批量插入50个用户");
        
        long userCount = userDAO.executeInTransactionWithResult(() -> userDAO.count());
        System.out.println("插入后用户总数: " + userCount);
        
        List<Long> userIds = new ArrayList<>();
        userDAO.executeInTransaction(() -> {
            List<User> allUsers = userDAO.findByPage(1, 50);
            for (User user : allUsers) {
                if (user.getUsername().startsWith("batchuser")) {
                    userIds.add(user.getId());
                }
            }
        });
        
        batchDAO.batchUpdateUserAges(userIds, 5);
        System.out.println("批量更新用户年龄(+5)");
        
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            Product product = new Product(
                    "批量产品" + i,
                    "批量产品描述" + i,
                    new BigDecimal(50.00 + i * 10),
                    100 + i,
                    "BATCH-" + String.format("%03d", i),
                    "批量测试"
            );
            products.add(product);
        }
        
        batchDAO.batchInsertProducts(products);
        System.out.println("批量插入20个产品");
        
        long productCount = productDAO.executeInTransactionWithResult(() -> productDAO.count());
        System.out.println("插入后产品总数: " + productCount);
        
        List<Long> productIds = new ArrayList<>();
        productDAO.executeInTransaction(() -> {
            List<Product> allProducts = productDAO.findByPage(1, 30);
            for (Product product : allProducts) {
                if (product.getSku().startsWith("BATCH-")) {
                    productIds.add(product.getId());
                }
            }
        });
        
        batchDAO.batchUpdateProductPrices(productIds, new BigDecimal("1.15"));
        System.out.println("批量更新产品价格(+15%)");
        
        int updatedCount = userDAO.executeInTransactionWithResult(() -> userDAO.bulkUpdateUserAge(1));
        System.out.println("批量更新用户年龄结果: " + updatedCount + " 行受影响");
        
        int productUpdatedCount = productDAO.executeInTransactionWithResult(() -> 
                productDAO.bulkUpdatePrices(new BigDecimal("0.05")));
        System.out.println("批量更新产品价格结果: " + productUpdatedCount + " 行受影响");
    }
    
    private static void testAdvancedQueries(UserDAO userDAO, ProductDAO productDAO) {
        System.out.println("\n--- 测试高级查询 ---");
        
        userDAO.executeInTransaction(() -> {
            List<User> usersByAgeRange = userDAO.findByAgeRange(25, 35);
            System.out.println("年龄25-35的用户: " + usersByAgeRange.size());
            
            List<User> sortedUsers = userDAO.findUsersSortedByCreatedDate();
            System.out.println("按创建时间排序的用户: " + sortedUsers.size());
            
            List<User> pageUsers = userDAO.findByPage(1, 10);
            System.out.println("第1页用户(10个): " + pageUsers.size());
            
            List<User> page2Users = userDAO.findByPage(2, 10);
            System.out.println("第2页用户(10个): " + page2Users.size());
        });
        
        productDAO.executeInTransaction(() -> {
            List<Product> lowStock = productDAO.findLowStockProducts(120);
            System.out.println("低库存产品(<120): " + lowStock.size());
            
            List<Product> priceRange = productDAO.findByPriceRange(
                    new BigDecimal("100.00"), 
                    new BigDecimal("300.00")
            );
            System.out.println("价格100-300的产品: " + priceRange.size());
            
            List<Product> sortedByPrice = productDAO.findProductsSortedByPrice();
            System.out.println("按价格排序的产品: " + sortedByPrice.size());
            
            List<Product> sortedByStock = productDAO.findProductsSortedByStock();
            System.out.println("按库存排序的产品: " + sortedByStock.size());
        });
    }
}
