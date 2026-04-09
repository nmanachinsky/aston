package com.aston.userservice.controller;

import com.aston.userservice.dto.UserCreateRequest;
import com.aston.userservice.dto.UserResponse;
import com.aston.userservice.dto.UserUpdateRequest;
import com.aston.userservice.exception.GlobalExceptionHandler;
import com.aston.userservice.exception.UserNotFoundException;
import com.aston.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserControllerImpl.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Тесты UserController (MockMvc)")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    // ─────────────────────── POST /api/users ───────────────────────

    @Test
    @DisplayName("POST /api/users: создаёт пользователя и возвращает 201")
    void createUser_ShouldReturn201AndCreatedUser() throws Exception {
        // given
        UserCreateRequest request = new UserCreateRequest("Анна", "anna@example.com", 25);
        UserResponse response = buildResponse(1L, "Анна", "anna@example.com", 25);
        when(userService.createUser(any(UserCreateRequest.class))).thenReturn(response);

        // when / then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Анна"))
                .andExpect(jsonPath("$.email").value("anna@example.com"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    @DisplayName("POST /api/users: возвращает 400 при дублирующемся email")
    void createUser_WhenDuplicateEmail_ShouldReturn400() throws Exception {
        // given
        UserCreateRequest request = new UserCreateRequest("Анна", "anna@example.com", 25);
        when(userService.createUser(any(UserCreateRequest.class)))
                .thenThrow(new IllegalArgumentException("Пользователь с email=anna@example.com уже существует"));

        // when / then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Пользователь с email=anna@example.com уже существует"));
    }

    @Test
    @DisplayName("POST /api/users: возвращает 400 при невалидном теле запроса")
    void createUser_WhenInvalidBody_ShouldReturn400() throws Exception {
        // given — пустое имя и некорректный email
        UserCreateRequest request = new UserCreateRequest("", "not-an-email", 25);

        // when / then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ─────────────────────── GET /api/users ───────────────────────

    @Test
    @DisplayName("GET /api/users: возвращает список пользователей")
    void getAllUsers_ShouldReturn200WithList() throws Exception {
        // given
        List<UserResponse> users = List.of(
                buildResponse(1L, "Анна", "anna@example.com", 25),
                buildResponse(2L, "Борис", "boris@example.com", 30)
        );
        when(userService.getAllUsers()).thenReturn(users);

        // when / then
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("anna@example.com"))
                .andExpect(jsonPath("$[1].email").value("boris@example.com"));
    }

    @Test
    @DisplayName("GET /api/users: возвращает пустой список если пользователей нет")
    void getAllUsers_WhenEmpty_ShouldReturn200WithEmptyList() throws Exception {
        // given
        when(userService.getAllUsers()).thenReturn(List.of());

        // when / then
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─────────────────────── GET /api/users/{id} ───────────────────────

    @Test
    @DisplayName("GET /api/users/{id}: возвращает пользователя по id")
    void getUserById_WhenExists_ShouldReturn200() throws Exception {
        // given
        UserResponse response = buildResponse(1L, "Анна", "anna@example.com", 25);
        when(userService.getUserById(1L)).thenReturn(response);

        // when / then
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Анна"));
    }

    @Test
    @DisplayName("GET /api/users/{id}: возвращает 404 если пользователь не найден")
    void getUserById_WhenNotExists_ShouldReturn404() throws Exception {
        // given
        when(userService.getUserById(99L)).thenThrow(new UserNotFoundException(99L));

        // when / then
        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ─────────────────────── PUT /api/users/{id} ───────────────────────

    @Test
    @DisplayName("PUT /api/users/{id}: обновляет пользователя и возвращает 200")
    void updateUser_ShouldReturn200WithUpdatedUser() throws Exception {
        // given
        UserUpdateRequest request = new UserUpdateRequest("Новое Имя", "new@example.com", 26);
        UserResponse response = buildResponse(1L, "Новое Имя", "new@example.com", 26);
        when(userService.updateUser(eq(1L), any(UserUpdateRequest.class))).thenReturn(response);

        // when / then
        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новое Имя"))
                .andExpect(jsonPath("$.email").value("new@example.com"));
    }

    @Test
    @DisplayName("PUT /api/users/{id}: возвращает 400 при невалидном теле запроса")
    void updateUser_WhenInvalidBody_ShouldReturn400() throws Exception {
        // given — пустое имя и некорректный email
        UserUpdateRequest request = new UserUpdateRequest("", "not-an-email", 25);

        // when / then
        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("PUT /api/users/{id}: возвращает 404 если пользователь не найден")
    void updateUser_WhenNotExists_ShouldReturn404() throws Exception {
        // given
        UserUpdateRequest request = new UserUpdateRequest("Имя", "email@example.com", 25);
        when(userService.updateUser(eq(99L), any(UserUpdateRequest.class)))
                .thenThrow(new UserNotFoundException(99L));

        // when / then
        mockMvc.perform(put("/api/users/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ─────────────────────── DELETE /api/users/{id} ───────────────────────

    @Test
    @DisplayName("DELETE /api/users/{id}: удаляет пользователя и возвращает 204")
    void deleteUser_WhenExists_ShouldReturn204() throws Exception {
        // given
        doNothing().when(userService).deleteUser(1L);

        // when / then
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/users/{id}: возвращает 404 если пользователь не найден")
    void deleteUser_WhenNotExists_ShouldReturn404() throws Exception {
        // given
        doThrow(new UserNotFoundException(99L)).when(userService).deleteUser(99L);

        // when / then
        mockMvc.perform(delete("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ─────────────────────── helper ───────────────────────

    private UserResponse buildResponse(Long id, String name, String email, int age) {
        return new UserResponse(id, name, email, age, LocalDateTime.now());
    }
}
