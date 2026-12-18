
package com.bookhub.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DBUtil implements ServletContextListener {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("BookHubPU");

    public static EntityManagerFactory getEmFactory() {
        return emf;
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public static void close() {
        if (emf.isOpen()) {
            emf.close();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        close();
    }
}
