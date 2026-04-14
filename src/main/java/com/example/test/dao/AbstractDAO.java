package com.example.test.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public abstract class AbstractDAO<T, ID extends Serializable> {
    
    protected final SessionFactory sessionFactory;
    protected final Class<T> entityClass;
    
    public AbstractDAO(SessionFactory sessionFactory, Class<T> entityClass) {
        this.sessionFactory = sessionFactory;
        this.entityClass = entityClass;
    }
    
    protected Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }
    
    public T save(T entity) {
        Session session = getCurrentSession();
        session.persist(entity);
        return entity;
    }
    
    public T update(T entity) {
        Session session = getCurrentSession();
        session.merge(entity);
        return entity;
    }
    
    public void delete(T entity) {
        Session session = getCurrentSession();
        session.remove(entity);
    }
    
    public void deleteById(ID id) {
        Session session = getCurrentSession();
        T entity = session.find(entityClass, id);
        if (entity != null) {
            session.remove(entity);
        }
    }
    
    public Optional<T> findById(ID id) {
        Session session = getCurrentSession();
        T entity = session.find(entityClass, id);
        return Optional.ofNullable(entity);
    }
    
    public List<T> findAll() {
        Session session = getCurrentSession();
        String hql = "from " + entityClass.getSimpleName();
        Query<T> query = session.createQuery(hql, entityClass);
        return query.list();
    }
    
    public List<T> findByPage(int pageNumber, int pageSize) {
        Session session = getCurrentSession();
        String hql = "from " + entityClass.getSimpleName();
        Query<T> query = session.createQuery(hql, entityClass);
        query.setFirstResult((pageNumber - 1) * pageSize);
        query.setMaxResults(pageSize);
        return query.list();
    }
    
    public long count() {
        Session session = getCurrentSession();
        String hql = "select count(*) from " + entityClass.getSimpleName();
        Query<Long> query = session.createQuery(hql, Long.class);
        return query.getSingleResult();
    }
    
    public boolean existsById(ID id) {
        Session session = getCurrentSession();
        String hql = "select count(*) > 0 from " + entityClass.getSimpleName() + " where id = :id";
        Query<Boolean> query = session.createQuery(hql, Boolean.class);
        query.setParameter("id", id);
        return query.getSingleResult();
    }
    
    public void executeInTransaction(Runnable operation) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            operation.run();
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
    
    public <R> R executeInTransactionWithResult(java.util.function.Supplier<R> operation) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            R result = operation.get();
            transaction.commit();
            return result;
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
