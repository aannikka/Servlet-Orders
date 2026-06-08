package repositories;

import entities.Order;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.Transaction;
import utils.HibernateUtil;

import java.util.List;
import java.util.Optional;

@Slf4j
public class OrderDAO {

    public Order save(Order order) {
        log.info("Saving order for date: {} and cost: {}", order.getDate(), order.getCost());
        Transaction transaction = null;
        try(Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(order);
            transaction.commit();
            return order;
        } catch (RuntimeException e) {
            if(transaction != null) {
                transaction.rollback();
            } throw e;
        }
    }

    public Optional<Order> update(Order order) {
        log.info("Updating order for id: {}", order.getId());
        Transaction transaction = null;
        try(Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Order orderMerged = session.merge(order);
            transaction.commit();
            return Optional.of(orderMerged);
        }  catch (RuntimeException e) {
            if(transaction != null) {
                transaction.rollback();
            } throw e;
        }
    }

    public boolean delete(Long id) {
        log.info("Deleting order for id: {}", id);
        Transaction transaction = null;
        try(Session session = HibernateUtil.getSessionFactory().openSession()) {
            Order order = session.find(Order.class, id);
            if(order == null) {
                log.warn("Order with id: {} was not found", id);
                return false;
            }
            transaction = session.beginTransaction();
            session.remove(order);
            transaction.commit();
            return true;
        } catch (RuntimeException e) {
            if(transaction != null) {
                transaction.rollback();
            } throw e;
        }
    }

    public Optional<Order> findById(Long id) {
        log.info("Finding order for id: {}", id);
        try(Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(Order.class, id));
        }
    }

    public List<Order> findAll() {
        log.info("Finding all orders");
        try(Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Order", Order.class).list();
        }
    }

}
