package com.aston.userservice.dao;

import com.aston.userservice.entity.UserEntity;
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
    public UserEntity save(UserEntity userEntity) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(userEntity);
            transaction.commit();
            logger.debug("Пользователь сохранён: {}", userEntity);
            return userEntity;
        } catch (Exception ex) {
            rollback(transaction);
            logger.error("Ошибка при сохранении пользователя: {}", userEntity, ex);
            throw new DaoException("Не удалось сохранить пользователя", ex);
        }
    }

    @Override
    public Optional<UserEntity> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            UserEntity userEntity = session.get(UserEntity.class, id);
            logger.debug("Поиск пользователя по id={}: {}", id, userEntity != null ? "найден" : "не найден");
            return Optional.ofNullable(userEntity);
        } catch (Exception ex) {
            logger.error("Ошибка при поиске пользователя по id={}", id, ex);
            throw new DaoException("Не удалось найти пользователя по id=" + id, ex);
        }
    }

    @Override
    public List<UserEntity> findAll() {
        try (Session session = sessionFactory.openSession()) {
            List<UserEntity> userEntities = session.createQuery("FROM UserEntity ORDER BY id", UserEntity.class).list();
            logger.debug("Получено пользователей из БД: {}", userEntities.size());
            return userEntities;
        } catch (Exception ex) {
            logger.error("Ошибка при получении списка пользователей", ex);
            throw new DaoException("Не удалось получить список пользователей", ex);
        }
    }

    @Override
    public UserEntity update(UserEntity userEntity) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            UserEntity merged = session.merge(userEntity);
            transaction.commit();
            logger.debug("Пользователь обновлён: {}", merged);
            return merged;
        } catch (Exception ex) {
            rollback(transaction);
            logger.error("Ошибка при обновлении пользователя: {}", userEntity, ex);
            throw new DaoException("Не удалось обновить пользователя", ex);
        }
    }

    @Override
    public void deleteById(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            UserEntity userEntity = session.get(UserEntity.class, id);
            if (userEntity != null) {
                session.remove(userEntity);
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
                            "SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email", Long.class)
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
