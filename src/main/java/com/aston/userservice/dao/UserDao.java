package com.aston.userservice.dao;

import com.aston.userservice.entity.UserEntity;
import com.aston.userservice.exception.DaoException;

import java.util.List;
import java.util.Optional;

/**
 * Интерфейс объекта доступа к данным (DAO) для сущности {@link UserEntity}.
 *
 * <p>Определяет контракт для выполнения CRUD-операций над пользователями
 * в базе данных. Реализации данного интерфейса несут ответственность
 * за управление транзакциями и обработку исключений уровня персистентности.</p>
 */
public interface UserDao {

    /**
     * Сохраняет нового пользователя в базе данных.
     *
     * @param userEntity сущность пользователя для сохранения; не должна быть {@code null}
     * @return сохранённый пользователь с присвоенным идентификатором
     * @throws DaoException если возникла ошибка при сохранении
     */
    UserEntity save(UserEntity userEntity);

    /**
     * Находит пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя; не должен быть {@code null}
     * @return {@link Optional} содержащий пользователя, если найден, иначе пустой {@link Optional}
     * @throws DaoException если возникла ошибка при поиске
     */
    Optional<UserEntity> findById(Long id);

    /**
     * Возвращает список всех пользователей из базы данных.
     *
     * @return неизменяемый список всех пользователей; пустой список, если пользователей нет
     * @throws DaoException если возникла ошибка при получении данных
     */
    List<UserEntity> findAll();

    /**
     * Обновляет данные существующего пользователя в базе данных.
     *
     * @param userEntity сущность пользователя с обновлёнными данными; не должна быть {@code null}
     * @return обновлённый пользователь
     * @throws DaoException если возникла ошибка при обновлении
     */
    UserEntity update(UserEntity userEntity);

    /**
     * Удаляет пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя для удаления; не должен быть {@code null}
     * @throws DaoException если возникла ошибка при удалении
     */
    void deleteById(Long id);

    /**
     * Проверяет, существует ли пользователь с указанным адресом электронной почты.
     *
     * @param email адрес электронной почты для проверки; не должен быть {@code null}
     * @return {@code true} если пользователь с таким email существует, иначе {@code false}
     * @throws DaoException если возникла ошибка при проверке
     */
    boolean existsByEmail(String email);
}
