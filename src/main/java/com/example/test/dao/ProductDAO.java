package com.example.test.dao;

import com.example.test.entity.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ProductDAO extends AbstractDAO<Product, Long> {
    
    public ProductDAO(SessionFactory sessionFactory) {
        super(sessionFactory, Product.class);
    }
    
    public Optional<Product> findBySku(String sku) {
        Session session = getCurrentSession();
        String hql = "from Product where sku = :sku";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("sku", sku);
        return query.uniqueResultOptional();
    }
    
    public List<Product> findByCategory(String category) {
        Session session = getCurrentSession();
        String hql = "from Product where category = :category";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("category", category);
        return query.list();
    }
    
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        Session session = getCurrentSession();
        String hql = "from Product where price between :minPrice and :maxPrice";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("minPrice", minPrice);
        query.setParameter("maxPrice", maxPrice);
        return query.list();
    }
    
    public List<Product> findLowStockProducts(int threshold) {
        Session session = getCurrentSession();
        String hql = "from Product where stockQuantity < :threshold and isActive = true";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("threshold", threshold);
        return query.list();
    }
    
    public List<Product> findActiveProducts() {
        Session session = getCurrentSession();
        String hql = "from Product where isActive = true";
        Query<Product> query = session.createQuery(hql, Product.class);
        return query.list();
    }
    
    public List<Product> findByNameContaining(String name) {
        Session session = getCurrentSession();
        String hql = "from Product where name like :name";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("name", "%" + name + "%");
        return query.list();
    }
    
    public List<Product> findProductsWithCustomFunction() {
        Session session = getCurrentSession();
        String hql = "select new Product(" +
                "custom_upper(name), " +
                "description, " +
                "custom_round(price, 2), " +
                "stockQuantity, " +
                "sku, " +
                "category" +
                ") from Product where isActive = true";
        Query<Product> query = session.createQuery(hql, Product.class);
        return query.list();
    }
    
    public BigDecimal calculateTotalInventoryValue() {
        Session session = getCurrentSession();
        String hql = "select sum(price * stockQuantity) from Product where isActive = true";
        Query<BigDecimal> query = session.createQuery(hql, BigDecimal.class);
        return query.getSingleResult();
    }
    
    public long countActiveProducts() {
        Session session = getCurrentSession();
        String hql = "select count(*) from Product where isActive = true";
        Query<Long> query = session.createQuery(hql, Long.class);
        return query.getSingleResult();
    }
    
    public List<Product> findProductsSortedByPrice() {
        Session session = getCurrentSession();
        String hql = "from Product order by price asc";
        Query<Product> query = session.createQuery(hql, Product.class);
        return query.list();
    }
    
    public List<Product> findProductsSortedByStock() {
        Session session = getCurrentSession();
        String hql = "from Product order by stockQuantity desc";
        Query<Product> query = session.createQuery(hql, Product.class);
        return query.list();
    }
    
    public int bulkUpdatePrices(BigDecimal percentageIncrease) {
        Session session = getCurrentSession();
        String hql = "update Product set price = price * :multiplier where isActive = true";
        Query<?> query = session.createQuery(hql);
        query.setParameter("multiplier", BigDecimal.ONE.add(percentageIncrease));
        return query.executeUpdate();
    }
    
    public int bulkDeactivateProducts(int minStock) {
        Session session = getCurrentSession();
        String hql = "update Product set isActive = false where stockQuantity < :minStock";
        Query<?> query = session.createQuery(hql);
        query.setParameter("minStock", minStock);
        return query.executeUpdate();
    }
    
    public int bulkDeleteInactiveProducts() {
        Session session = getCurrentSession();
        String hql = "delete from Product where isActive = false";
        Query<?> query = session.createQuery(hql);
        return query.executeUpdate();
    }
    
    public List<Product> findProductsUsingCustomMathFunction() {
        Session session = getCurrentSession();
        String hql = "from Product where custom_power(price, 2) > :threshold";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("threshold", new BigDecimal("10000"));
        return query.list();
    }
    
    public List<Product> findProductsWithCustomHashFunction() {
        Session session = getCurrentSession();
        String hql = "from Product where custom_md5(sku) = :hash";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("hash", "c4ca4238a0b923820dcc509a6f75849b");
        return query.list();
    }
}
