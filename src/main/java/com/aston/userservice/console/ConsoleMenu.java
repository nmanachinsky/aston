package com.aston.userservice.console;

import com.aston.userservice.entity.User;
import com.aston.userservice.exception.UserNotFoundException;
import com.aston.userservice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

/**
 * Консольный интерфейс для взаимодействия с пользователем.
 *
 * <p>Отображает меню операций CRUD и обрабатывает ввод пользователя,
 * делегируя бизнес-логику в {@link UserService}.</p>
 */
public class ConsoleMenu {

    private static final Logger logger = LoggerFactory.getLogger(ConsoleMenu.class);

    private static final String SEPARATOR = "-----------------------------";
    private static final String MENU =
            "\n=== Управление пользователями ===" +
            "\n1. Создать пользователя" +
            "\n2. Найти пользователя по ID" +
            "\n3. Показать всех пользователей" +
            "\n4. Обновить пользователя" +
            "\n5. Удалить пользователя" +
            "\n0. Выход" +
            "\nВведите номер команды: ";

    private final UserService userService;
    private final Scanner scanner;

    /**
     * Создаёт консольное меню с указанным сервисом.
     *
     * @param userService сервис управления пользователями; не должен быть {@code null}
     */
    public ConsoleMenu(UserService userService) {
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Запускает основной цикл консольного меню.
     * Продолжает работу до тех пор, пока пользователь не выберет «Выход».
     */
    public void run() {
        logger.info("Запуск консольного приложения user-service");
        boolean running = true;
        while (running) {
            System.out.print(MENU);
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1" -> handleCreate();
                case "2" -> handleFindById();
                case "3" -> handleFindAll();
                case "4" -> handleUpdate();
                case "5" -> handleDelete();
                case "0" -> {
                    running = false;
                    System.out.println("До свидания!");
                    logger.info("Приложение завершило работу");
                }
                default -> System.out.println("Неизвестная команда. Повторите ввод.");
            }
        }
    }

    private void handleCreate() {
        System.out.println(SEPARATOR);
        System.out.print("Имя: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Возраст: ");
        String ageInput = scanner.nextLine().trim();

        try {
            int age = Integer.parseInt(ageInput);
            User created = userService.createUser(name, email, age);
            System.out.println("Пользователь создан:\n" + formatUser(created));
        } catch (NumberFormatException ex) {
            System.out.println("Ошибка: возраст должен быть числом.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка валидации: " + ex.getMessage());
        }
    }

    private void handleFindById() {
        System.out.println(SEPARATOR);
        System.out.print("Введите ID пользователя: ");
        String idInput = scanner.nextLine().trim();

        try {
            long id = Long.parseLong(idInput);
            User user = userService.getUserById(id);
            System.out.println("Найден:\n" + formatUser(user));
        } catch (NumberFormatException ex) {
            System.out.println("Ошибка: ID должен быть числом.");
        } catch (UserNotFoundException ex) {
            System.out.println("Не найден: " + ex.getMessage());
        }
    }

    private void handleFindAll() {
        System.out.println(SEPARATOR);
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Список пользователей пуст.");
        } else {
            System.out.println("Всего пользователей: " + users.size());
            users.forEach(u -> System.out.println(formatUser(u)));
        }
    }

    private void handleUpdate() {
        System.out.println(SEPARATOR);
        System.out.print("ID пользователя для обновления: ");
        String idInput = scanner.nextLine().trim();

        try {
            long id = Long.parseLong(idInput);
            System.out.print("Новое имя: ");
            String name = scanner.nextLine().trim();
            System.out.print("Новый email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Новый возраст: ");
            String ageInput = scanner.nextLine().trim();
            int age = Integer.parseInt(ageInput);

            User updated = userService.updateUser(id, name, email, age);
            System.out.println("Пользователь обновлён:\n" + formatUser(updated));
        } catch (NumberFormatException ex) {
            System.out.println("Ошибка: некорректный числовой ввод.");
        } catch (UserNotFoundException ex) {
            System.out.println("Не найден: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка валидации: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        System.out.println(SEPARATOR);
        System.out.print("ID пользователя для удаления: ");
        String idInput = scanner.nextLine().trim();

        try {
            long id = Long.parseLong(idInput);
            userService.deleteUser(id);
            System.out.println("Пользователь с ID=" + id + " успешно удалён.");
        } catch (NumberFormatException ex) {
            System.out.println("Ошибка: ID должен быть числом.");
        } catch (UserNotFoundException ex) {
            System.out.println("Не найден: " + ex.getMessage());
        }
    }

    private String formatUser(User user) {
        return String.format(
                "  ID:         %d%n  Имя:        %s%n  Email:      %s%n  Возраст:    %d%n  Создан:     %s",
                user.getId(), user.getName(), user.getEmail(),
                user.getAge(), user.getCreatedAt()
        );
    }
}
