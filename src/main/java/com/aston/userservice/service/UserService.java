package com.aston.userservice.service;

import com.aston.userservice.entity.UserEntity;
import com.aston.userservice.exception.UserNotFoundException;

import java.util.List;

/**
 * Интерфейс сервиса для управления пользователями.
 *
 * <p>Определяет бизнес-операции над сущностью {@link UserEntity}.
 * Сервис является промежуточным слоем между консольным интерфейсом
 * и уровнем доступа к данным {@link com.aston.userservice.dao.UserDao}.</p>
 */
public interface UserService {

    /**
     * Создаёт нового пользователя.
     *
     * <p>Перед созданием проверяется уникальность адреса электронной почты.
     * Поле {@code createdAt} устанавливается автоматически в момент создания.</p>
     *
     * @param name  имя пользователя; не должно быть {@code null} или пустым
     * @param email адрес электронной почты; не должен быть {@code null} и должен быть уникальным
     * @param age   возраст пользователя; должен быть положительным числом
     * @return созданный пользователь с присвоенным идентификатором
     * @throws IllegalArgumentException если email уже используется или данные некорректны
     */
    UserEntity createUser(String name, String email, Integer age);

    /**
     * Находит пользователя по идентификатору.
     *
     * @param id идентификатор пользователя; не должен быть {@code null}
     * @return найденный пользователь
     * @throws UserNotFoundException если пользователь с указанным {@code id} не существует
     */
    UserEntity getUserById(Long id);

    /**
     * Возвращает список всех зарегистрированных пользователей.
     *
     * @return список всех пользователей; пустой список, если пользователей нет
     */
    List<UserEntity> getAllUsers();

    /**
     * Обновляет данные существующего пользователя.
     *
     * <p>Если новый email отличается от текущего, проверяется его уникальность.</p>
     *
     * @param id    идентификатор обновляемого пользователя; не должен быть {@code null}
     * @param name  новое имя пользователя; не должно быть {@code null} или пустым
     * @param email новый адрес электронной почты; не должен быть {@code null}
     * @param age   новый возраст пользователя; должен быть положительным числом
     * @return обновлённый пользователь
     * @throws UserNotFoundException    если пользователь с указанным {@code id} не существует
     * @throws IllegalArgumentException если новый email уже используется другим пользователем
     */
    UserEntity updateUser(Long id, String name, String email, Integer age);

    /**
     * Удаляет пользователя по идентификатору.
     *
     * @param id идентификатор пользователя для удаления; не должен быть {@code null}
     * @throws UserNotFoundException если пользователь с указанным {@code id} не существует
     */
    void deleteUser(Long id);
}
