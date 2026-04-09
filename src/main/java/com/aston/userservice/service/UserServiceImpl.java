package com.aston.userservice.service;

import com.aston.userservice.dto.UserCreateRequest;
import com.aston.userservice.dto.UserResponse;
import com.aston.userservice.dto.UserUpdateRequest;
import com.aston.userservice.entity.UserEntity;
import com.aston.userservice.exception.UserNotFoundException;
import com.aston.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Реализация {@link UserService} на основе Spring Data JPA.
 */
@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Пользователь с email=" + request.email() + " уже существует");
        }

        UserEntity entity = new UserEntity(request.name(), request.email(), request.age());
        UserEntity saved = userRepository.save(entity);
        logger.info("[UserService] Создан пользователь: id={}, email={}", saved.getId(), saved.getEmail());
        return toResponse(saved);
    }

    @Override
    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public List<UserResponse> getAllUsers() {
        List<UserResponse> users = userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
        logger.info("[UserService] Получено пользователей: {}", users.size());
        return users;
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        UserEntity existing = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new IllegalArgumentException("Пользователь с email=" + request.email() + " уже существует");
        }

        existing.setName(request.name());
        existing.setEmail(request.email());
        existing.setAge(request.age());

        UserEntity updated = userRepository.save(existing);
        logger.info("[UserService] Пользователь обновлён: id={}", updated.getId());
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
        logger.info("[UserService] Пользователь удалён: id={}", id);
    }

    private UserResponse toResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getAge(),
                entity.getCreatedAt()
        );
    }
}
