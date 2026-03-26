package com.aston.userservice;

import com.aston.userservice.console.ConsoleMenu;
import com.aston.userservice.dao.UserDao;
import com.aston.userservice.dao.UserDaoImpl;
import com.aston.userservice.service.UserService;
import com.aston.userservice.service.UserServiceImpl;
import com.aston.userservice.util.HibernateUtil;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Точка входа в консольное приложение user-service.
 */
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Запуск user-service...");
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        try {
            UserDao userDao = new UserDaoImpl(sessionFactory);
            UserService userService = new UserServiceImpl(userDao);
            ConsoleMenu menu = new ConsoleMenu(userService);
            menu.run();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
