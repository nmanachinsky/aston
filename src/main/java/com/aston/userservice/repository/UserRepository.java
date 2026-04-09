package com.aston.userservice.repository;

import com.aston.userservice.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий для работы с {@link UserEntity}.
 * Версии Spring Data JPA управляет транзакциями и сессиями автоматически.
 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * Проверяет существование пользователя с указанным email.
     */
    boolean existsByEmail(String email);

    /**
     * Проверяет, занят ли email другим пользователем (используется при обновлении).
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
