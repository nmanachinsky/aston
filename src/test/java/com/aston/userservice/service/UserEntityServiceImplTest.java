package com.aston.userservice.service;

import com.aston.userservice.dto.UserCreateRequest;
import com.aston.userservice.dto.UserResponse;
import com.aston.userservice.dto.UserUpdateRequest;
import com.aston.userservice.entity.UserEntity;
import com.aston.userservice.exception.UserNotFoundException;
import com.aston.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульные тесты UserServiceImpl")
class UserEntityServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity testEntity;

    @BeforeEach
    void setUp() {
        testEntity = new UserEntity("Иван Иванов", "ivan@example.com", 30);
        testEntity.setId(1L);
        // Эмулируем @PrePersist — в unit-тестах JPA lifecycle не срабатывает
        testEntity.setCreatedAt(LocalDateTime.now());
    }

    // ─────────────────────── createUser ───────────────────────

    @Test
    @DisplayName("createUser: успешное создание пользователя")
    void createUser_ShouldSaveAndReturnResponse() {
        // given
        UserCreateRequest request = new UserCreateRequest("Иван Иванов", "ivan@example.com", 30);
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testEntity);

        // when
        UserResponse result = userService.createUser(request);

        // then
        assertThat(result.name()).isEqualTo("Иван Иванов");
        assertThat(result.email()).isEqualTo("ivan@example.com");
        assertThat(result.age()).isEqualTo(30);
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    @DisplayName("createUser: дублирующийся email бросает исключение")
    void createUser_WhenEmailAlreadyExists_ShouldThrowIllegalArgument() {
        // given
        UserCreateRequest request = new UserCreateRequest("Иван", "ivan@example.com", 25);
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(true);

        // when / then
        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ivan@example.com");

        verify(userRepository, never()).save(any());
    }

    // ─────────────────────── getUserById ───────────────────────

    @Test
    @DisplayName("getUserById: возвращает DTO при нахождении")
    void getUserById_WhenExists_ShouldReturnResponse() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testEntity));

        // when
        UserResponse result = userService.getUserById(1L);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.email()).isEqualTo("ivan@example.com");
    }

    @Test
    @DisplayName("getUserById: бросает UserNotFoundException если не найден")
    void getUserById_WhenNotExists_ShouldThrowUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ─────────────────────── getAllUsers ───────────────────────

    @Test
    @DisplayName("getAllUsers: возвращает список DTO")
    void getAllUsers_ShouldReturnAllUsers() {
        // given
        UserEntity second = new UserEntity("Пётр Петров", "petr@example.com", 40);
        second.setId(2L);
        second.setCreatedAt(LocalDateTime.now());
        when(userRepository.findAll()).thenReturn(List.of(testEntity, second));

        // when
        List<UserResponse> result = userService.getAllUsers();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).email()).isEqualTo("ivan@example.com");
        assertThat(result.get(1).email()).isEqualTo("petr@example.com");
    }

    @Test
    @DisplayName("getAllUsers: возвращает пустой список если пользователей нет")
    void getAllUsers_WhenEmpty_ShouldReturnEmptyList() {
        // given
        when(userRepository.findAll()).thenReturn(List.of());

        // when
        List<UserResponse> result = userService.getAllUsers();

        // then
        assertThat(result).isEmpty();
    }

    // ─────────────────────── updateUser ───────────────────────

    @Test
    @DisplayName("updateUser: успешное обновление пользователя")
    void updateUser_ShouldUpdateAndReturnResponse() {
        // given
        UserUpdateRequest request = new UserUpdateRequest("Иван Обновлённый", "ivan_new@example.com", 31);
        UserEntity updated = new UserEntity("Иван Обновлённый", "ivan_new@example.com", 31);
        updated.setId(1L);
        updated.setCreatedAt(testEntity.getCreatedAt());

        when(userRepository.findById(1L)).thenReturn(Optional.of(testEntity));
        when(userRepository.existsByEmailAndIdNot("ivan_new@example.com", 1L)).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenReturn(updated);

        // when
        UserResponse result = userService.updateUser(1L, request);

        // then
        assertThat(result.name()).isEqualTo("Иван Обновлённый");
        assertThat(result.email()).isEqualTo("ivan_new@example.com");
    }

    @Test
    @DisplayName("updateUser: новый email занят другим пользователем бросает исключение")
    void updateUser_WhenNewEmailAlreadyTaken_ShouldThrowIllegalArgument() {
        // given
        UserUpdateRequest request = new UserUpdateRequest("Иван", "taken@example.com", 30);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testEntity));
        when(userRepository.existsByEmailAndIdNot("taken@example.com", 1L)).thenReturn(true);

        // when / then
        assertThatThrownBy(() -> userService.updateUser(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("taken@example.com");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateUser: пользователь не найден бросает UserNotFoundException")
    void updateUser_WhenNotFound_ShouldThrowUserNotFound() {
        // given
        UserUpdateRequest request = new UserUpdateRequest("Имя", "email@example.com", 25);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> userService.updateUser(99L, request))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ─────────────────────── deleteUser ───────────────────────

    @Test
    @DisplayName("deleteUser: успешное удаление пользователя")
    void deleteUser_WhenExists_ShouldDelete() {
        // given
        when(userRepository.existsById(1L)).thenReturn(true);

        // when
        userService.deleteUser(1L);

        // then
        verify(userRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteUser: пользователь не найден бросает UserNotFoundException")
    void deleteUser_WhenNotFound_ShouldThrowUserNotFound() {
        // given
        when(userRepository.existsById(99L)).thenReturn(false);

        // when / then
        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");

        verify(userRepository, never()).deleteById(any());
    }
}
