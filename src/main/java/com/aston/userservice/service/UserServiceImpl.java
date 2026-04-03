package com.aston.userservice.service;

import com.aston.userservice.dao.UserDao;
import com.aston.userservice.entity.UserEntity;
import com.aston.userservice.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Реализация {@link UserService}, делегирующая операции с БД в {@link UserDao}.
 */
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserDao userDao;

    /**
     * Создаёт экземпляр сервиса с указанным DAO.
     *
     * @param userDao объект доступа к данным; не должен быть {@code null}
     */
    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserEntity createUser(String name, String email, Integer age) {
        validateName(name);
        validateEmail(email);
        validateAge(age);

        if (userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с email=" + email + " уже существует");
        }

        UserEntity userEntity = new UserEntity(name, email, age, LocalDateTime.now());
        UserEntity saved = userDao.save(userEntity);
        logger.info("Создан новый пользователь: id={}, email={}", saved.getId(), saved.getEmail());
        return saved;
    }

    @Override
    public UserEntity getUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Идентификатор пользователя не должен быть null");
        }
        return userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public List<UserEntity> getAllUsers() {
        List<UserEntity> userEntities = userDao.findAll();
        logger.info("Получено пользователей: {}", userEntities.size());
        return userEntities;
    }

    @Override
    public UserEntity updateUser(Long id, String name, String email, Integer age) {
        if (id == null) {
            throw new IllegalArgumentException("Идентификатор пользователя не должен быть null");
        }
        validateName(name);
        validateEmail(email);
        validateAge(age);

        UserEntity existing = userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (!existing.getEmail().equalsIgnoreCase(email) && userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с email=" + email + " уже существует");
        }

        existing.setName(name);
        existing.setEmail(email);
        existing.setAge(age);

        UserEntity updated = userDao.update(existing);
        logger.info("Пользователь обновлён: id={}", updated.getId());
        return updated;
    }

    @Override
    public void deleteUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Идентификатор пользователя не должен быть null");
        }
        userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        userDao.deleteById(id);
        logger.info("Пользователь удалён: id={}", id);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не должно быть пустым");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Имя пользователя не должно превышать 100 символов");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email не должен быть пустым");
        }
        if (!email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Некорректный формат email: " + email);
        }
    }

    private void validateAge(Integer age) {
        if (age == null) {
            throw new IllegalArgumentException("Возраст не должен быть null");
        }
        if (age < 1 || age > 150) {
            throw new IllegalArgumentException("Возраст должен быть от 1 до 150");
        }
    }
}
