package com.aston.userservice.service;

import com.aston.userservice.dto.UserCreateRequest;
import com.aston.userservice.dto.UserResponse;
import com.aston.userservice.dto.UserUpdateRequest;
import com.aston.userservice.exception.UserNotFoundException;

import java.util.List;

/**
 * Интерфейс сервиса для управления пользователями.
 *
 * <p>Принимает и возвращает DTO — entity не протекает за пределы сервисного слоя.</p>
 */
public interface UserService {

    /**
     * Создаёт нового пользователя.
     *
     * @param request данные для создания; поля валидируются через Bean Validation
     * @return DTO созданного пользователя с присвоенным идентификатором
     * @throws IllegalArgumentException если email уже занят
     */
    UserResponse createUser(UserCreateRequest request);

    /**
     * Возвращает пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return DTO найденного пользователя
     * @throws UserNotFoundException если пользователь не существует
     */
    UserResponse getUserById(Long id);

    /**
     * Возвращает список всех пользователей.
     *
     * @return список DTO; пустой список, если пользователей нет
     */
    List<UserResponse> getAllUsers();

    /**
     * Обновляет данные существующего пользователя.
     *
     * @param id      идентификатор обновляемого пользователя
     * @param request новые данные пользователя
     * @return DTO обновлённого пользователя
     * @throws UserNotFoundException    если пользователь не существует
     * @throws IllegalArgumentException если новый email занят другим пользователем
     */
    UserResponse updateUser(Long id, UserUpdateRequest request);

    /**
     * Удаляет пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @throws UserNotFoundException если пользователь не существует
     */
    void deleteUser(Long id);
}
