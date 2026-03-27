package com.aston.userservice.dao;

import com.aston.userservice.entity.User;
import com.aston.userservice.exception.DaoException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Реализация {@link UserDao} на основе Hibernate ORM.
 *
 * <p>Каждая операция выполняется в отдельной транзакции.
 * При возникновении исключения транзакция откатывается.</p>
 */
public class UserDaoImpl implements UserDao {

    private static final Logger logger = LoggerFactory.getLogger(UserDaoImpl.class);

    private final SessionFactory sessionFactory;

    /**
     * Создаёт новый экземпляр DAO с указанной фабрикой сессий.
     *
     * @param sessionFactory фабрика сессий Hibernate; не должна быть {@code null}
     */
    public UserDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public User save(User user) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            logger.debug("Пользователь сохранён: {}", user);
            return user;
        } catch (Exception ex) {
            rollback(transaction);
            logger.error("Ошибка при сохранении пользователя: {}", user, ex);
            throw new DaoException("Не удалось сохранить пользователя", ex);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            User user = session.get(User.class, id);
            logger.debug("Поиск пользователя по id={}: {}", id, user != null ? "найден" : "не найден");
            return Optional.ofNullable(user);
        } catch (Exception ex) {
            logger.error("Ошибка при поиске пользователя по id={}", id, ex);
            throw new DaoException("Не удалось найти пользователя по id=" + id, ex);
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {
            List<User> users = session.createQuery("FROM User ORDER BY id", User.class).list();
            logger.debug("Получено пользователей из БД: {}", users.size());
            return users;
        } catch (Exception ex) {
            logger.error("Ошибка при получении списка пользователей", ex);
            throw new DaoException("Не удалось получить список пользователей", ex);
        }
    }

    @Override
    public User update(User user) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            User merged = session.merge(user);
            transaction.commit();
            logger.debug("Пользователь обновлён: {}", merged);
            return merged;
        } catch (Exception ex) {
            rollback(transaction);
            logger.error("Ошибка при обновлении пользователя: {}", user, ex);
            throw new DaoException("Не удалось обновить пользователя", ex);
        }
    }

    @Override
    public void deleteById(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
                logger.debug("Пользователь удалён: id={}", id);
            } else {
                logger.warn("Попытка удалить несуществующего пользователя: id={}", id);
            }
            transaction.commit();
        } catch (Exception ex) {
            rollback(transaction);
            logger.error("Ошибка при удалении пользователя: id={}", id, ex);
            throw new DaoException("Не удалось удалить пользователя с id=" + id, ex);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.email = :email", Long.class)
                    .setParameter("email", email)
                    .uniqueResult();
            return count != null && count > 0;
        } catch (Exception ex) {
            logger.error("Ошибка при проверке email: {}", email, ex);
            throw new DaoException("Не удалось проверить существование email=" + email, ex);
        }
    }

    private void rollback(Transaction transaction) {
        if (transaction != null && transaction.isActive()) {
            try {
                transaction.rollback();
            } catch (Exception rollbackEx) {
                logger.error("Ошибка при откате транзакции", rollbackEx);
            }
        }
    }
}
