package com.aston.userservice.dao;

import com.aston.userservice.entity.User;
import com.aston.userservice.exception.DaoException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@DisplayName("Интеграционные тесты UserDaoImpl (Testcontainers)")
class UserDaoImplTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    private static SessionFactory sessionFactory;
    private UserDaoImpl userDao;

    @BeforeAll
    static void setUpSessionFactory() {
        Configuration cfg = new Configuration();
        cfg.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        cfg.setProperty("hibernate.connection.url", POSTGRES.getJdbcUrl());
        cfg.setProperty("hibernate.connection.username", POSTGRES.getUsername());
        cfg.setProperty("hibernate.connection.password", POSTGRES.getPassword());
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "false");
        cfg.setProperty("hibernate.jdbc.time_zone", "UTC");
        cfg.addAnnotatedClass(User.class);
        sessionFactory = cfg.buildSessionFactory();
    }

    @AfterAll
    static void tearDownSessionFactory() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl(sessionFactory);
    }

    @AfterEach
    void cleanUp() {
        // Очищаем таблицу после каждого теста
        try (var session = sessionFactory.openSession()) {
            var tx = session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            tx.commit();
        }
    }

    // ─────────────────────── save ───────────────────────

    @Test
    @DisplayName("save: сохраняет пользователя и присваивает id")
    void save_ShouldPersistUserAndAssignId() {
        User user = buildUser("Анна", "anna@example.com", 25);

        User saved = userDao.save(user);

        assertThat(saved.getId()).isNotNull().isPositive();
        assertThat(saved.getName()).isEqualTo("Анна");
        assertThat(saved.getEmail()).isEqualTo("anna@example.com");
    }

    @Test
    @DisplayName("save: дублирующийся email бросает DaoException")
    void save_WhenDuplicateEmail_ShouldThrowDaoException() {
        userDao.save(buildUser("Анна", "anna@example.com", 25));

        assertThatThrownBy(() -> userDao.save(buildUser("Другой", "anna@example.com", 30)))
                .isInstanceOf(DaoException.class);
    }

    // ─────────────────────── findById ───────────────────────

    @Test
    @DisplayName("findById: возвращает пользователя по существующему id")
    void findById_WhenExists_ShouldReturnUser() {
        User saved = userDao.save(buildUser("Борис", "boris@example.com", 35));

        Optional<User> found = userDao.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("boris@example.com");
    }

    @Test
    @DisplayName("findById: возвращает пустой Optional для несуществующего id")
    void findById_WhenNotExists_ShouldReturnEmpty() {
        Optional<User> found = userDao.findById(9999L);

        assertThat(found).isEmpty();
    }

    // ─────────────────────── findAll ───────────────────────

    @Test
    @DisplayName("findAll: возвращает всех сохранённых пользователей")
    void findAll_ShouldReturnAllUsers() {
        userDao.save(buildUser("Первый", "first@example.com", 20));
        userDao.save(buildUser("Второй", "second@example.com", 22));
        userDao.save(buildUser("Третий", "third@example.com", 24));

        List<User> users = userDao.findAll();

        assertThat(users).hasSize(3);
    }

    @Test
    @DisplayName("findAll: возвращает пустой список если таблица пуста")
    void findAll_WhenEmpty_ShouldReturnEmptyList() {
        List<User> users = userDao.findAll();

        assertThat(users).isEmpty();
    }

    // ─────────────────────── update ───────────────────────

    @Test
    @DisplayName("update: обновляет поля пользователя в БД")
    void update_ShouldModifyUserFields() {
        User saved = userDao.save(buildUser("Старое Имя", "old@example.com", 20));

        saved.setName("Новое Имя");
        saved.setEmail("new@example.com");
        saved.setAge(21);
        User updated = userDao.update(saved);

        assertThat(updated.getName()).isEqualTo("Новое Имя");
        assertThat(updated.getEmail()).isEqualTo("new@example.com");
        assertThat(updated.getAge()).isEqualTo(21);

        Optional<User> reloaded = userDao.findById(saved.getId());
        assertThat(reloaded).isPresent();
        assertThat(reloaded.get().getName()).isEqualTo("Новое Имя");
    }

    // ─────────────────────── deleteById ───────────────────────

    @Test
    @DisplayName("deleteById: удаляет пользователя из БД")
    void deleteById_WhenExists_ShouldRemoveUser() {
        User saved = userDao.save(buildUser("Временный", "temp@example.com", 18));
        Long id = saved.getId();

        userDao.deleteById(id);

        assertThat(userDao.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("deleteById: не бросает исключение при удалении несуществующего пользователя")
    void deleteById_WhenNotExists_ShouldNotThrow() {
        // Метод тихо пропускает удаление несуществующей записи
        userDao.deleteById(9999L);
        // Нет исключения — тест проходит
    }

    // ─────────────────────── existsByEmail ───────────────────────

    @Test
    @DisplayName("existsByEmail: возвращает true если email существует")
    void existsByEmail_WhenEmailExists_ShouldReturnTrue() {
        userDao.save(buildUser("Владимир", "vlad@example.com", 28));

        assertThat(userDao.existsByEmail("vlad@example.com")).isTrue();
    }

    @Test
    @DisplayName("existsByEmail: возвращает false если email не существует")
    void existsByEmail_WhenEmailNotExists_ShouldReturnFalse() {
        assertThat(userDao.existsByEmail("nonexistent@example.com")).isFalse();
    }

    // ─────────────────────── helper ───────────────────────

    private User buildUser(String name, String email, int age) {
        return new User(name, email, age, LocalDateTime.now());
    }
}
