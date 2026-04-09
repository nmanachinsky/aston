package com.aston.userservice.util;

import com.aston.userservice.entity.UserEntity;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Утилитарный класс для управления фабрикой сессий Hibernate.
 * Реализует паттерн Singleton для {@link SessionFactory}.
 */
public final class HibernateUtil {

    private static final Logger logger = LoggerFactory.getLogger(HibernateUtil.class);
    private static volatile SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    /**
     * Возвращает единственный экземпляр {@link SessionFactory}.
     * Инициализирует фабрику при первом обращении (ленивая инициализация, потокобезопасная).
     *
     * @return экземпляр {@link SessionFactory}
     * @throws ExceptionInInitializerError если инициализация фабрики завершилась ошибкой
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null) {
                    sessionFactory = buildSessionFactory();
                }
            }
        }
        return sessionFactory;
    }

    /**
     * Создаёт {@link SessionFactory} из файла конфигурации {@code hibernate.cfg.xml}.
     *
     * @return настроенный экземпляр {@link SessionFactory}
     */
    private static SessionFactory buildSessionFactory() {
        try {
            logger.info("Инициализация Hibernate SessionFactory...");
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");
            configuration.addAnnotatedClass(UserEntity.class);
            SessionFactory factory = configuration.buildSessionFactory();
            logger.info("Hibernate SessionFactory успешно инициализирована");
            return factory;
        } catch (Exception ex) {
            logger.error("Ошибка инициализации Hibernate SessionFactory", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Закрывает {@link SessionFactory} и освобождает ресурсы.
     * Следует вызывать при завершении работы приложения.
     */
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            logger.info("Закрытие Hibernate SessionFactory...");
            sessionFactory.close();
            sessionFactory = null;
            logger.info("Hibernate SessionFactory закрыта");
        }
    }
}
