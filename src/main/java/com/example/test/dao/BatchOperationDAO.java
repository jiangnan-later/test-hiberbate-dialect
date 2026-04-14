package com.example.test.dao;

import com.example.test.entity.User;
import com.example.test.entity.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class BatchOperationDAO {
    
    private final SessionFactory sessionFactory;
    private static final int BATCH_SIZE = 50;
    
    public BatchOperationDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    public void batchInsertUsers(List<User> users) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < users.size(); i++) {
                session.persist(users.get(i));
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchUpdateUsers(List<User> users) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < users.size(); i++) {
                session.merge(users.get(i));
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchDeleteUsers(List<Long> userIds) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < userIds.size(); i++) {
                User user = session.find(User.class, userIds.get(i));
                if (user != null) {
                    session.remove(user);
                }
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchInsertProducts(List<Product> products) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < products.size(); i++) {
                session.persist(products.get(i));
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchUpdateProducts(List<Product> products) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < products.size(); i++) {
                session.merge(products.get(i));
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchDeleteProducts(List<Long> productIds) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < productIds.size(); i++) {
                Product product = session.find(Product.class, productIds.get(i));
                if (product != null) {
                    session.remove(product);
                }
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchUpdateUserAges(List<Long> userIds, int ageIncrement) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < userIds.size(); i++) {
                User user = session.find(User.class, userIds.get(i));
                if (user != null && user.getAge() != null) {
                    user.setAge(user.getAge() + ageIncrement);
                    session.merge(user);
                }
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void batchUpdateProductPrices(List<Long> productIds, java.math.BigDecimal priceMultiplier) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            
            for (int i = 0; i < productIds.size(); i++) {
                Product product = session.find(Product.class, productIds.get(i));
                if (product != null) {
                    product.setPrice(product.getPrice().multiply(priceMultiplier));
                    session.merge(product);
                }
                
                if (i % BATCH_SIZE == 0) {
                    session.flush();
                    session.clear();
                }
            }
            
            session.flush();
            session.clear();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
}
