package com.aston.userservice.controller;

import com.aston.userservice.dto.UserCreateRequest;
import com.aston.userservice.dto.UserResponse;
import com.aston.userservice.dto.UserUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * REST API для управления пользователями.
 *
 * <p>Принимает и возвращает только DTO — entity никогда не покидает сервисный слой.</p>
 */
@RequestMapping("/api/users")
public interface UserController {

    /**
     * Создаёт нового пользователя.
     *
     * @param request тело запроса с данными пользователя
     * @return 201 Created с созданным пользователем
     */
    @PostMapping
    ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request);

    /**
     * Возвращает список всех пользователей.
     *
     * @return 200 OK со списком пользователей
     */
    @GetMapping
    ResponseEntity<List<UserResponse>> getAllUsers();

    /**
     * Возвращает пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return 200 OK с пользователем или 404 Not Found
     */
    @GetMapping("/{id}")
    ResponseEntity<UserResponse> getUserById(@PathVariable Long id);

    /**
     * Обновляет данные пользователя.
     *
     * @param id      идентификатор пользователя
     * @param request новые данные пользователя
     * @return 200 OK с обновлённым пользователем или 404 Not Found
     */
    @PutMapping("/{id}")
    ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request);

    /**
     * Удаляет пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return 204 No Content или 404 Not Found
     */
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteUser(@PathVariable Long id);
}
