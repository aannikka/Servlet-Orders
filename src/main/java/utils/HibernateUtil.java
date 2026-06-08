package utils;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

@Slf4j
public class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil(){}

    public static synchronized void init(){
        if(sessionFactory == null) {
            try {
                log.info("Creating Hibernate SessionFactory");
                sessionFactory = new Configuration().configure().buildSessionFactory();
            } catch (Exception e) {
                log.error(e.getMessage());
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    public static SessionFactory getSessionFactory() {
        if(sessionFactory == null){
            throw new IllegalStateException("SessionFactory is not initialized");
        }
        return sessionFactory;
    }

    public static synchronized void closeSessionFactory(){
        if(sessionFactory != null){
            log.info("Closing Hibernate SessionFactory");
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
