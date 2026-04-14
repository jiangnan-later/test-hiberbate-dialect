package com.example.test.dao;

import com.example.test.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class UserDAO extends AbstractDAO<User, Long> {
    
    public UserDAO(SessionFactory sessionFactory) {
        super(sessionFactory, User.class);
    }
    
    public Optional<User> findByUsername(String username) {
        Session session = getCurrentSession();
        String hql = "from User where username = :username";
        Query<User> query = session.createQuery(hql, User.class);
        query.setParameter("username", username);
        return query.uniqueResultOptional();
    }
    
    public Optional<User> findByEmail(String email) {
        Session session = getCurrentSession();
        String hql = "from User where email = :email";
        Query<User> query = session.createQuery(hql, User.class);
        query.setParameter("email", email);
        return query.uniqueResultOptional();
    }
    
    public List<User> findByAgeRange(int minAge, int maxAge) {
        Session session = getCurrentSession();
        String hql = "from User where age between :minAge and :maxAge";
        Query<User> query = session.createQuery(hql, User.class);
        query.setParameter("minAge", minAge);
        query.setParameter("maxAge", maxAge);
        return query.list();
    }
    
    public List<User> findByNameContaining(String name) {
        Session session = getCurrentSession();
        String hql = "from User where firstName like :name or lastName like :name";
        Query<User> query = session.createQuery(hql, User.class);
        query.setParameter("name", "%" + name + "%");
        return query.list();
    }
    
    public List<User> findUsersWithCustomFunction() {
        Session session = getCurrentSession();
        String hql = "select new User(" +
                "custom_upper(username), " +
                "custom_lower(email), " +
                "password" +
                ") from User";
        Query<User> query = session.createQuery(hql, User.class);
        return query.list();
    }
    
    public long countByAgeGreaterThan(int age) {
        Session session = getCurrentSession();
        String hql = "select count(*) from User where age > :age";
        Query<Long> query = session.createQuery(hql, Long.class);
        query.setParameter("age", age);
        return query.getSingleResult();
    }
    
    public List<User> findUsersSortedByAge() {
        Session session = getCurrentSession();
        String hql = "from User order by age asc";
        Query<User> query = session.createQuery(hql, User.class);
        return query.list();
    }
    
    public List<User> findUsersSortedByCreatedDate() {
        Session session = getCurrentSession();
        String hql = "from User order by createdAt desc";
        Query<User> query = session.createQuery(hql, User.class);
        return query.list();
    }
    
    public int bulkUpdateUserAge(int ageIncrement) {
        Session session = getCurrentSession();
        String hql = "update User set age = age + :increment where age is not null";
        Query<?> query = session.createQuery(hql);
        query.setParameter("increment", ageIncrement);
        return query.executeUpdate();
    }
    
    public int bulkDeleteInactiveUsers() {
        Session session = getCurrentSession();
        String hql = "delete from User where age < 18";
        Query<?> query = session.createQuery(hql);
        return query.executeUpdate();
    }
    
    public List<User> findUsersWithCustomDateFilter(String datePattern) {
        Session session = getCurrentSession();
        String hql = "from User where custom_date_format(createdAt, :pattern) = :formattedDate";
        Query<User> query = session.createQuery(hql, User.class);
        query.setParameter("pattern", "%Y-%m-%d");
        query.setParameter("formattedDate", datePattern);
        return query.list();
    }
}
