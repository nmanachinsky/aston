package com.aston.userservice.service;

import com.aston.userservice.dao.UserDao;
import com.aston.userservice.entity.UserEntity;
import com.aston.userservice.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Модульные тесты UserServiceImpl")
class UserEntityServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity testUserEntity;

    @BeforeEach
    void setUp() {
        testUserEntity = new UserEntity("Иван Иванов", "ivan@example.com", 30, LocalDateTime.now());
        testUserEntity.setId(1L);
    }

    // ─────────────────────── createUser ───────────────────────

    @Test
    @DisplayName("createUser: успешное создание пользователя")
    void createUser_ShouldSaveAndReturnUser() {
        when(userDao.existsByEmail("ivan@example.com")).thenReturn(false);
        when(userDao.save(any(UserEntity.class))).thenReturn(testUserEntity);

        UserEntity result = userService.createUser("Иван Иванов", "ivan@example.com", 30);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Иван Иванов");
        assertThat(result.getEmail()).isEqualTo("ivan@example.com");

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userDao).save(captor.capture());
        assertThat(captor.getValue().getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("createUser: дублирующийся email бросает исключение")
    void createUser_WhenEmailAlreadyExists_ShouldThrowIllegalArgument() {
        when(userDao.existsByEmail("ivan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser("Иван", "ivan@example.com", 25))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ivan@example.com");

        verify(userDao, never()).save(any());
    }

    @Test
    @DisplayName("createUser: пустое имя бросает исключение")
    void createUser_WhenNameIsBlank_ShouldThrowIllegalArgument() {
        assertThatThrownBy(() -> userService.createUser("  ", "ivan@example.com", 25))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Имя");

        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("createUser: некорректный email бросает исключение")
    void createUser_WhenEmailIsInvalid_ShouldThrowIllegalArgument() {
        assertThatThrownBy(() -> userService.createUser("Иван", "not-an-email", 25))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");

        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("createUser: недопустимый возраст бросает исключение")
    void createUser_WhenAgeIsInvalid_ShouldThrowIllegalArgument() {
        assertThatThrownBy(() -> userService.createUser("Иван", "ivan@example.com", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Возраст");

        assertThatThrownBy(() -> userService.createUser("Иван", "ivan@example.com", 200))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Возраст");
    }

    // ─────────────────────── getUserById ───────────────────────

    @Test
    @DisplayName("getUserById: возвращает пользователя при нахождении")
    void getUserById_WhenExists_ShouldReturnUser() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUserEntity));

        UserEntity result = userService.getUserById(1L);

        assertThat(result).isEqualTo(testUserEntity);
        verify(userDao).findById(1L);
    }

    @Test
    @DisplayName("getUserById: бросает UserNotFoundException если не найден")
    void getUserById_WhenNotExists_ShouldThrowUserNotFound() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("getUserById: null id бросает исключение")
    void getUserById_WhenIdIsNull_ShouldThrowIllegalArgument() {
        assertThatThrownBy(() -> userService.getUserById(null))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userDao);
    }

    // ─────────────────────── getAllUsers ───────────────────────

    @Test
    @DisplayName("getAllUsers: возвращает список пользователей")
    void getAllUsers_ShouldReturnAllUsers() {
        List<UserEntity> expected = List.of(testUserEntity,
                new UserEntity("Петр Петров", "petr@example.com", 40, LocalDateTime.now()));
        when(userDao.findAll()).thenReturn(expected);

        List<UserEntity> result = userService.getAllUsers();

        assertThat(result).hasSize(2).isEqualTo(expected);
    }

    @Test
    @DisplayName("getAllUsers: возвращает пустой список если пользователей нет")
    void getAllUsers_WhenEmpty_ShouldReturnEmptyList() {
        when(userDao.findAll()).thenReturn(List.of());

        List<UserEntity> result = userService.getAllUsers();

        assertThat(result).isEmpty();
    }

    // ─────────────────────── updateUser ───────────────────────

    @Test
    @DisplayName("updateUser: успешное обновление пользователя")
    void updateUser_ShouldUpdateAndReturnUser() {
        UserEntity updated = new UserEntity("Иван Обновлённый", "ivan_new@example.com", 31, testUserEntity.getCreatedAt());
        updated.setId(1L);

        when(userDao.findById(1L)).thenReturn(Optional.of(testUserEntity));
        when(userDao.existsByEmail("ivan_new@example.com")).thenReturn(false);
        when(userDao.update(any(UserEntity.class))).thenReturn(updated);

        UserEntity result = userService.updateUser(1L, "Иван Обновлённый", "ivan_new@example.com", 31);

        assertThat(result.getName()).isEqualTo("Иван Обновлённый");
        assertThat(result.getEmail()).isEqualTo("ivan_new@example.com");
    }

    @Test
    @DisplayName("updateUser: использование того же email не проверяет уникальность")
    void updateUser_WhenSameEmail_ShouldNotCheckUniqueness() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUserEntity));
        when(userDao.update(any(UserEntity.class))).thenReturn(testUserEntity);

        userService.updateUser(1L, "Иван Обновлённый", "ivan@example.com", 31);

        verify(userDao, never()).existsByEmail(anyString());
    }

    @Test
    @DisplayName("updateUser: новый email уже занят другим пользователем бросает исключение")
    void updateUser_WhenNewEmailAlreadyTaken_ShouldThrowIllegalArgument() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUserEntity));
        when(userDao.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(1L, "Иван", "taken@example.com", 30))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("taken@example.com");

        verify(userDao, never()).update(any());
    }

    @Test
    @DisplayName("updateUser: пользователь не найден бросает UserNotFoundException")
    void updateUser_WhenNotFound_ShouldThrowUserNotFound() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(99L, "Имя", "email@example.com", 25))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ─────────────────────── deleteUser ───────────────────────

    @Test
    @DisplayName("deleteUser: успешное удаление пользователя")
    void deleteUser_WhenExists_ShouldDelete() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUserEntity));
        doNothing().when(userDao).deleteById(1L);

        userService.deleteUser(1L);

        verify(userDao).deleteById(1L);
    }

    @Test
    @DisplayName("deleteUser: пользователь не найден бросает UserNotFoundException")
    void deleteUser_WhenNotFound_ShouldThrowUserNotFound() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");

        verify(userDao, never()).deleteById(any());
    }
}
